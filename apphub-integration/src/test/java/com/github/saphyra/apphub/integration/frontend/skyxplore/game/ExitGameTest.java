package com.github.saphyra.apphub.integration.frontend.skyxplore.game;

import com.github.saphyra.apphub.integration.action.frontend.index.IndexPageActions;
import com.github.saphyra.apphub.integration.action.frontend.modules.ModulesPageActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.SkyXploreLobbyCreationFlow;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.character.SkyXploreCharacterActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.game.SkyXploreGameActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.game.SkyXploreMapActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.game.SkyXploreModifySurfaceActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.game.SkyXplorePlanetActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.game.SkyXploreSolarSystemActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.lobby.SkyXploreLobbyPageActions;
import com.github.saphyra.apphub.integration.action.frontend.skyxplore.main_menu.SkyXploreMainMenuActions;
import com.github.saphyra.apphub.integration.core.SeleniumTest;
import com.github.saphyra.apphub.integration.framework.AwaitilityWrapper;
import com.github.saphyra.apphub.integration.framework.Constants;
import com.github.saphyra.apphub.integration.framework.Navigation;
import com.github.saphyra.apphub.integration.structure.api.modules.ModuleLocation;
import com.github.saphyra.apphub.integration.structure.api.user.RegistrationParameters;
import com.github.saphyra.apphub.integration.structure.view.skyxplore.SavedGame;
import com.github.saphyra.apphub.integration.structure.view.skyxplore.Surface;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ExitGameTest extends SeleniumTest {
    /**
     * Tests exiting a game with and without saving progress.
     *
     * <ul>
     *   <li>Exiting without saving discards terraformation.</li>
     *   <li>Exiting after saving preserves terraformation state.</li>
     *   <li>Loading previous version of the game</li>
     * </ul>
     */
    @Test(groups = {"fe", "skyxplore"})
    public void exitWithAndWithoutSaving() {
        WebDriver driver = extractDriver();
        RegistrationParameters registrationParameters = RegistrationParameters.validParameters();
        Navigation.toIndexPage(getServerPort(), driver);
        IndexPageActions.registerUser(driver, registrationParameters);

        ModulesPageActions.openModule(getServerPort(), driver, ModuleLocation.SKYXPLORE);

        SkyXploreCharacterActions.createCharacter(driver);
        SkyXploreLobbyCreationFlow.setUpLobbyWithPlayers(driver, registrationParameters.getUsername());
        SkyXploreLobbyPageActions.setReady(driver);
        SkyXploreLobbyPageActions.startGameCreation(driver);

        AwaitilityWrapper.create(60, 1)
            .until(() -> SkyXploreGameActions.isGameLoaded(driver))
            .assertTrue("Game not loaded.");

        SkyXploreMapActions.getSolarSystem(driver).click();
        SkyXploreSolarSystemActions.getPlanet(driver)
            .click();

        Surface surface = AwaitilityWrapper.getWithWait(() -> SkyXplorePlanetActions.findEmptySurface(driver, Constants.SURFACE_TYPE_DESERT), surface1 -> true)
            .orElseThrow(() -> new RuntimeException("Surfaces are not loaded."));
        String surfaceId = surface.getSurfaceId();
        surface.openModifySurfaceWindow(driver);

        SkyXploreModifySurfaceActions.startTerraformation(driver, Constants.SURFACE_TYPE_CONCRETE);

        AwaitilityWrapper.createDefault()
            .until(() -> SkyXplorePlanetActions.findBySurfaceId(driver, surfaceId).filter(Surface::isTerraformationInProgress).isPresent())
            .assertTrue("Terraformation is not started.");

        SkyXploreGameActions.exit(driver);

        loadGame(driver, 0);

        SkyXploreMapActions.getSolarSystem(driver).click();
        SkyXploreSolarSystemActions.getPlanet(driver)
            .click();

        surface = AwaitilityWrapper.getOptionalWithWait(() -> SkyXplorePlanetActions.findBySurfaceId(driver, surfaceId), Optional::isPresent)
            .orElseThrow(() -> new RuntimeException("Game is not loaded"));

        assertThat(surface.isTerraformationInProgress()).isFalse();

        surface.openModifySurfaceWindow(driver);
        SkyXploreModifySurfaceActions.startTerraformation(driver, Constants.SURFACE_TYPE_CONCRETE);

        AwaitilityWrapper.createDefault()
            .until(() -> SkyXplorePlanetActions.findBySurfaceId(driver, surfaceId).filter(Surface::isTerraformationInProgress).isPresent())
            .assertTrue("Terraformation is not started.");

        SkyXploreGameActions.saveAndExit(driver);

        loadGame(driver, 0);

        SkyXploreMapActions.getSolarSystem(driver).click();
        SkyXploreSolarSystemActions.getPlanet(driver)
            .click();

        surface = AwaitilityWrapper.getOptionalWithWait(() -> SkyXplorePlanetActions.findBySurfaceId(driver, surfaceId), Optional::isPresent)
            .orElseThrow(() -> new RuntimeException("Game is not loaded"));

        assertThat(surface.isTerraformationInProgress()).isTrue();

        SkyXploreGameActions.exit(driver);

        loadGame(driver, 1);

        SkyXploreMapActions.getSolarSystem(driver).click();
        SkyXploreSolarSystemActions.getPlanet(driver)
            .click();

        surface = AwaitilityWrapper.getOptionalWithWait(() -> SkyXplorePlanetActions.findBySurfaceId(driver, surfaceId), Optional::isPresent)
            .orElseThrow(() -> new RuntimeException("Game is not loaded"));

        assertThat(surface.isTerraformationInProgress()).isFalse();
    }

    private static void loadGame(WebDriver driver, int gameSaveIndex) {
        SkyXploreMainMenuActions.openSavedGames(driver);
        SavedGame savedGame = AwaitilityWrapper.getListWithWait(() -> SkyXploreMainMenuActions.getSavedGames(driver), savedGames -> !savedGames.isEmpty())
            .getFirst();

        AwaitilityWrapper.getListWithWait(savedGame::getSaves, savedGames -> !savedGames.isEmpty())
            .get(gameSaveIndex)
            .load(driver);

        SkyXploreLobbyPageActions.setReady(driver);
        SkyXploreLobbyPageActions.startGameCreation(driver);

        AwaitilityWrapper.createDefault()
            .until(() -> SkyXploreGameActions.isGameLoaded(driver))
            .assertTrue("Game not loaded.");
    }
}
