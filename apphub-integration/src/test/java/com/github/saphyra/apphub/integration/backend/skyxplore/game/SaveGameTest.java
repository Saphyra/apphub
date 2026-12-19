package com.github.saphyra.apphub.integration.backend.skyxplore.game;

import com.github.saphyra.apphub.integration.action.backend.IndexPageActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreCharacterActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreFlow;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreLobbyActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreSavedGameActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.game.SkyXploreGameActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.game.SkyXplorePlanetActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.game.SkyXploreSolarSystemActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.game.SkyXploreSurfaceActions;
import com.github.saphyra.apphub.integration.core.BackEndTest;
import com.github.saphyra.apphub.integration.framework.AwaitilityWrapper;
import com.github.saphyra.apphub.integration.framework.Constants;
import com.github.saphyra.apphub.integration.framework.ResponseValidator;
import com.github.saphyra.apphub.integration.framework.db.dynamodb.UserDynamoDbRepository;
import com.github.saphyra.apphub.integration.structure.api.skyxplore.Player;
import com.github.saphyra.apphub.integration.structure.api.skyxplore.SkyXploreCharacterModel;
import com.github.saphyra.apphub.integration.structure.api.skyxplore.game.ConstructionResponse;
import com.github.saphyra.apphub.integration.structure.api.user.RegistrationParameters;
import com.github.saphyra.apphub.integration.ws.ApphubWsClient;
import com.github.saphyra.apphub.integration.ws.model.WebSocketEvent;
import com.github.saphyra.apphub.integration.ws.model.WebSocketEventName;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class SaveGameTest extends BackEndTest {
    /**
     * Tests game persistence by exiting with and without saving.
     *
     * <ul>
     *   <li>exiting without saving results in no terraformation data.</li>
     *   <li>exiting after saving preserves terraformation state.</li>
     * </ul>
     */
    @Test(groups = {"be", "skyxplore"})
    public void saveGame() {
        RegistrationParameters userData1 = RegistrationParameters.validParameters();
        SkyXploreCharacterModel characterModel1 = SkyXploreCharacterModel.valid();
        int serverPort = getServerPort();
        String accessToken1 = IndexPageActions.registerAndLogin(serverPort, userData1);
        SkyXploreCharacterActions.createOrUpdateCharacter(serverPort, accessToken1, characterModel1);
        UUID userId1 = UserDynamoDbRepository.getUserIdByEmail(userData1.getEmail());

        RegistrationParameters userData2 = RegistrationParameters.validParameters();
        SkyXploreCharacterModel characterModel2 = SkyXploreCharacterModel.valid();
        String accessToken2 = IndexPageActions.registerAndLogin(serverPort, userData2);
        SkyXploreCharacterActions.createOrUpdateCharacter(serverPort, accessToken2, characterModel2);
        UUID userId2 = UserDynamoDbRepository.getUserIdByEmail(userData2.getEmail());

        SkyXploreFlow.startGame(serverPort, new Player(accessToken1, userId1), new Player(accessToken2, userId2));

        notHost(accessToken2);

        UUID planetId = SkyXploreSolarSystemActions.getPopulatedPlanet(serverPort, accessToken1)
            .getPlanetId();
        UUID surfaceId = SkyXplorePlanetActions.findEmptySurface(serverPort, accessToken1, planetId, Constants.SURFACE_TYPE_DESERT);
        UUID gameId = AwaitilityWrapper.getListWithWait(() -> SkyXploreSavedGameActions.getSavedGames(serverPort, accessToken1), savedGameResponses -> !savedGameResponses.isEmpty())
            .getFirst()
            .getGameId();
        UUID firstGameSaveId = SkyXploreSavedGameActions.getGameSaves(serverPort, accessToken1, gameId)
            .getFirst()
            .getGameSaveId();

        exitAfterSaving(accessToken1, planetId, surfaceId, gameId, firstGameSaveId);
    }

    private void exitAfterSaving(String hostAccessToken, UUID planetId, UUID surfaceId, UUID gameId, UUID firstGameSaveId) {
        SkyXploreSurfaceActions.terraform(getServerPort(), hostAccessToken, planetId, surfaceId, Constants.SURFACE_TYPE_CONCRETE);

        SkyXploreGameActions.saveGame(getServerPort(), hostAccessToken);
        SkyXploreGameActions.exit(getServerPort(), hostAccessToken);

        //Verify old save
        loadGame(hostAccessToken, gameId, firstGameSaveId);
        ConstructionResponse oldTerraformation = SkyXplorePlanetActions.findSurfaceBySurfaceId(SkyXplorePlanetActions.getSurfaces(getServerPort(), hostAccessToken, planetId), surfaceId)
            .orElseThrow(() -> new RuntimeException("Surface not found."))
            .getTerraformation();
        assertThat(oldTerraformation).isNull();

        SkyXploreGameActions.exit(getServerPort(), hostAccessToken);

        //Verify new save
        UUID newGameSaveId = SkyXploreSavedGameActions.getGameSaves(getServerPort(), hostAccessToken, gameId)
            .stream()
            .filter(gameSaveResponse -> !gameSaveResponse.getGameSaveId().equals(firstGameSaveId))
            .toList()
            .getFirst()
            .getGameSaveId();

        loadGame(hostAccessToken, gameId, newGameSaveId);
        ConstructionResponse terraformation = SkyXplorePlanetActions.findSurfaceBySurfaceId(SkyXplorePlanetActions.getSurfaces(getServerPort(), hostAccessToken, planetId), surfaceId)
            .orElseThrow(() -> new RuntimeException("Surface not found."))
            .getTerraformation();
        assertThat(terraformation).isNotNull();
    }

    private static void loadGame(String hostAccessToken, UUID gameId, UUID gameSaveId) {
        SkyXploreLobbyActions.loadGame(getServerPort(), hostAccessToken, gameId, gameSaveId);
        ApphubWsClient lobbyWsClient = ApphubWsClient.createSkyXploreLobby(getServerPort(), hostAccessToken, "lobby");
        WebSocketEvent readyEvent = WebSocketEvent.builder()
            .eventName(WebSocketEventName.SKYXPLORE_LOBBY_SET_READINESS)
            .payload(true)
            .build();
        lobbyWsClient.send(readyEvent);
        SkyXploreLobbyActions.startGame(getServerPort(), hostAccessToken);

        lobbyWsClient.awaitForEvent(WebSocketEventName.SKYXPLORE_LOBBY_GAME_LOADED, 60)
            .orElseThrow(() -> new RuntimeException("GameLoaded event not arrived."));
    }

    private static void notHost(String playerAccessToken) {
        Response response = SkyXploreGameActions.getSaveGameResponse(getServerPort(), playerAccessToken);
        ResponseValidator.verifyForbiddenOperation(response);
    }
}
