package com.github.saphyra.apphub.integration.frontend.skyxplore.lobby;

import com.github.saphyra.apphub.integration.action.frontend.skyxplore.SkyXploreUtils;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.game.SkyXploreGameActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.lobby.SkyXploreLobbyPageActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.main_menu.SkyXploreFriendshipActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.main_menu.SkyXploreMainMenuActions;
import com.github.saphyra.apphub.integration.core.SeleniumTest;
import com.github.saphyra.apphub.integration.framework.AwaitilityWrapper;
import com.github.saphyra.apphub.integration.framework.BiWrapper;
import com.github.saphyra.apphub.integration.framework.ToastMessageUtil;
import com.github.saphyra.apphub.integration.framework.endpoints.skyxplore.SkyXploreGameEndpoints;
import com.github.saphyra.apphub.integration.framework.endpoints.skyxplore.SkyXploreLobbyEndpoints;
import com.github.saphyra.apphub.integration.localization.LocalizedText;
import com.github.saphyra.apphub.integration.structure.api.user.RegistrationParameters;
import com.github.saphyra.apphub.integration.structure.view.skyxplore.LobbyPlayer;
import com.github.saphyra.apphub.integration.structure.view.skyxplore.SavedGame;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
public class GameCrudTest extends SeleniumTest {
    /**
     * Tests creating a lobby, starting a game, and handling various error scenarios.
     *
     * <ul>
     *   <li>Create lobby with valid name; verify navigation to lobby page.</li>
     *   <li>Attempt to start game when members not ready; expect error toast.</li>
     *   <li>Start game successfully after all members are ready.</li>
     *   <li>Recreate lobby from existing game and accept invitation.</li>
     *   <li>Verify errors for missing players, incomplete readiness, and unavailable friends.</li>
     *   <li>Delete GameSave</li>
     *   <li>Delete Game</li>
     * </ul>
     */
    @Test(groups = {"fe", "skyxplore"})
    public void gameCrud() {
        List<WebDriver> drivers = extractDrivers(3);
        WebDriver driver1 = drivers.get(0);
        WebDriver driver2 = drivers.get(1);
        WebDriver driver3 = drivers.get(2);

        RegistrationParameters userData1 = RegistrationParameters.validParameters();
        RegistrationParameters userData2 = RegistrationParameters.validParameters();
        RegistrationParameters userData3 = RegistrationParameters.validParameters();

        SkyXploreUtils.registerAndNavigateToMainMenu(getServerPort(), List.of(new BiWrapper<>(driver1, userData1), new BiWrapper<>(driver2, userData2), new BiWrapper<>(driver3, userData3)));

        SkyXploreFriendshipActions.setUpFriendship(driver1, driver2, userData1.getUsername(), userData2.getUsername());
        SkyXploreFriendshipActions.setUpFriendship(driver1, driver3, userData1.getUsername(), userData3.getUsername());

        SkyXploreMainMenuActions.openCreateGameDialog(driver1);

        createLobby_gameNameTooShort(driver1);
        createLobby_gameNameTooLong(driver1);
        createLobby(driver1);
        startGame_notReady(driver1);
        startGame(driver1, driver2, userData1, userData2);
        createLobbyFromExistingGame(driver1, driver2, userData1);
        startGame_notAllMembersReady(driver1, driver2);
        checkIfNotMemberFriendIsNotAvailableToInvite(driver1);
        checkIfMemberFriendIsAvailableToInvite(driver1, driver2);
        startGame_notAllMembersPresent(driver1);
        deleteGameSave(driver1);
        deleteGame(driver1);
    }

    private void deleteGame(WebDriver driver) {
        AwaitilityWrapper.getListWithWait(() -> SkyXploreMainMenuActions.getSavedGames(driver), savedGames -> !savedGames.isEmpty())
            .getFirst()
            .delete(driver);

        AwaitilityWrapper.awaitAssert(() -> assertThat(SkyXploreMainMenuActions.getSavedGames(driver)).isEmpty());
    }

    private void deleteGameSave(WebDriver driver) {
        SkyXploreGameActions.exit(driver);
        SkyXploreMainMenuActions.openSavedGames(driver);

        SavedGame savedGame = AwaitilityWrapper.getListWithWait(() -> SkyXploreMainMenuActions.getSavedGames(driver), savedGames -> !savedGames.isEmpty())
            .getFirst();
        AwaitilityWrapper.getListWithWait(savedGame::getSaves, savedGames -> !savedGames.isEmpty())
            .getFirst()
            .delete();

        AwaitilityWrapper.awaitAssert(() -> assertThat(savedGame.getSaves()).isEmpty());
    }

    private static void createLobby_gameNameTooShort(WebDriver driver1) {
        SkyXploreMainMenuActions.fillGameName(driver1, "aa");
        SkyXploreMainMenuActions.verifyInvalidGameName(driver1, "Game name too short. (Minimum 3 characters)");
    }

    private static void createLobby_gameNameTooLong(WebDriver driver1) {
        SkyXploreMainMenuActions.fillGameName(driver1, Stream.generate(() -> "a").limit(31).collect(Collectors.joining()));
        SkyXploreMainMenuActions.verifyInvalidGameName(driver1, "Game name too long. (Maximum 30 characters)");
    }

    private static void createLobby(WebDriver driver1) {
        SkyXploreMainMenuActions.fillGameName(driver1, "game-name");

        AwaitilityWrapper.awaitAssert(() -> SkyXploreMainMenuActions.verifyValidGameName(driver1));

        SkyXploreMainMenuActions.submitGameCreationForm(driver1);

        AwaitilityWrapper.createDefault()
            .until(() -> driver1.getCurrentUrl().endsWith(SkyXploreLobbyEndpoints.SKYXPLORE_LOBBY_PAGE))
            .assertTrue("SkyXplore Lobby page is not loaded.");
    }

    private static void startGame_notReady(WebDriver driver1) {
        SkyXploreLobbyPageActions.startGameCreation(driver1);

        ToastMessageUtil.verifyErrorToast(driver1, LocalizedText.SKYXPLORE_LOBBY_PLAYERS_NOT_READY);
    }

    private static void startGame(WebDriver driver1, WebDriver driver2, RegistrationParameters userData1, RegistrationParameters userData2) {
        SkyXploreLobbyPageActions.inviteFriend(driver1, userData2.getUsername());
        SkyXploreMainMenuActions.acceptInvitation(driver2, userData1.getUsername());

        SkyXploreLobbyPageActions.setReady(driver1);
        SkyXploreLobbyPageActions.setReady(driver2);

        LobbyPlayer lobbyPlayer = SkyXploreLobbyPageActions.findPlayerValidated(driver1, userData1.getUsername());
        AwaitilityWrapper.createDefault()
            .until(lobbyPlayer::isReady)
            .assertTrue();

        SkyXploreLobbyPageActions.startGameCreation(driver1);
        AwaitilityWrapper.create(60, 1)
            .until(() -> driver1.getCurrentUrl().endsWith(SkyXploreGameEndpoints.SKYXPLORE_GAME_PAGE))
            .assertTrue("SkyXplore Game page is not loaded for host.");

        AwaitilityWrapper.create(60, 1)
            .until(() -> driver2.getCurrentUrl().endsWith(SkyXploreGameEndpoints.SKYXPLORE_GAME_PAGE))
            .assertTrue("SkyXplore Game page is not loaded for member.");
    }

    private static void createLobbyFromExistingGame(WebDriver driver1, WebDriver driver2, RegistrationParameters userData1) {
        SkyXploreGameActions.exit(driver1);
        SkyXploreGameActions.exit(driver2);

        SkyXploreMainMenuActions.openSavedGames(driver1);
        SavedGame savedGame = AwaitilityWrapper.getListWithWait(() -> SkyXploreMainMenuActions.getSavedGames(driver1), savedGames -> !savedGames.isEmpty())
            .getFirst();
        AwaitilityWrapper.getListWithWait(savedGame::getSaves, savedGames -> !savedGames.isEmpty())
            .getFirst()
            .load(driver1);

        SkyXploreMainMenuActions.acceptInvitation(driver2, userData1.getUsername());
    }

    private static void startGame_notAllMembersReady(WebDriver driver1, WebDriver driver2) {
        AwaitilityWrapper.createDefault()
            .until(() -> SkyXploreLobbyPageActions.getOnlineFriends(driver1).isEmpty())
            .assertTrue("Friend is still marked as active despite accepting invitation.");

        AwaitilityWrapper.createDefault()
            .until(() -> SkyXploreLobbyPageActions.getOnlineFriends(driver2).isEmpty())
            .assertTrue("Friend is still marked as active despite accepting invitation.");

        SkyXploreLobbyPageActions.startGameCreation(driver1);

        ToastMessageUtil.verifyErrorToast(driver1, LocalizedText.SKYXPLORE_LOBBY_PLAYERS_NOT_READY);
    }

    private static void checkIfNotMemberFriendIsNotAvailableToInvite(WebDriver driver1) {
        AwaitilityWrapper.awaitAssert(() -> assertThat(SkyXploreLobbyPageActions.getOnlineFriends(driver1)).isEmpty());
    }

    private static void checkIfMemberFriendIsAvailableToInvite(WebDriver driver1, WebDriver driver2) {
        SkyXploreLobbyPageActions.exitLobby(driver2);
        AwaitilityWrapper.createDefault()
            .until(() -> !SkyXploreLobbyPageActions.getOnlineFriends(driver1).isEmpty())
            .assertTrue("Exited lobby member not invitable");
    }

    private static void startGame_notAllMembersPresent(WebDriver driver1) {
        SkyXploreLobbyPageActions.setReady(driver1);

        SkyXploreLobbyPageActions.startGameCreation(driver1);
        SkyXploreLobbyPageActions.startGameWithMissingPlayers(driver1);

        AwaitilityWrapper.create(120, 5)
            .until(() -> driver1.getCurrentUrl().endsWith(SkyXploreGameEndpoints.SKYXPLORE_GAME_PAGE));
    }
}
