package com.github.saphyra.apphub.integration.backend.skyxplore;

import com.github.saphyra.apphub.integration.action.backend.AccountActions;
import com.github.saphyra.apphub.integration.action.backend.IndexPageActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreCharacterActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreFlow;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreFriendActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreSavedGameActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.SkyXploreSettingActions;
import com.github.saphyra.apphub.integration.action.backend.skyxplore.game.SkyXploreGameActions;
import com.github.saphyra.apphub.integration.core.BackEndTest;
import com.github.saphyra.apphub.integration.framework.AwaitilityWrapper;
import com.github.saphyra.apphub.integration.framework.db.DatabaseUtil;
import com.github.saphyra.apphub.integration.framework.db.dynamodb.UserDynamoDbRepository;
import com.github.saphyra.apphub.integration.structure.api.skyxplore.Player;
import com.github.saphyra.apphub.integration.structure.api.skyxplore.SkyXploreCharacterModel;
import com.github.saphyra.apphub.integration.structure.api.skyxplore.setting.SettingModel;
import com.github.saphyra.apphub.integration.structure.api.skyxplore.setting.SettingType;
import com.github.saphyra.apphub.integration.structure.api.user.RegistrationParameters;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

public class SkyXploreDataDeletedWithUserTest extends BackEndTest {
    private static final String ALLIANCE_NAME = "alliance-name";

    /**
     * Tests that deleting a user removes all associated SkyXplore data such as characters, friendships, and friend requests.
     *
     * <ul>
     *   <li>validate that character table for the deleted user is empty</li>
     *   <li>validate that friendship records involving the deleted user are removed</li>
     *   <li>validate that friend request records sent by the deleted user are cleared</li>
     * </ul>
     */
    @Test(groups = {"skyxplore", "be"})
    public void skyXploreDataDeletedWithUser() {
        RegistrationParameters userData = RegistrationParameters.validParameters();
        String accessToken = IndexPageActions.registerAndLogin(getServerPort(), userData);
        UUID userId = UserDynamoDbRepository.getUserIdByEmail(userData.getEmail());
        SkyXploreCharacterActions.createOrUpdateCharacter(getServerPort(), accessToken, SkyXploreCharacterModel.valid());

        RegistrationParameters userData2 = RegistrationParameters.validParameters();
        String accessToken2 = IndexPageActions.registerAndLogin(getServerPort(), userData2);
        UUID userId2 = UserDynamoDbRepository.getUserIdByEmail(userData2.getEmail());
        SkyXploreCharacterActions.createOrUpdateCharacter(getServerPort(), accessToken2, SkyXploreCharacterModel.valid());

        RegistrationParameters userData3 = RegistrationParameters.validParameters();
        String accessToken3 = IndexPageActions.registerAndLogin(getServerPort(), userData3);
        UUID userId3 = UserDynamoDbRepository.getUserIdByEmail(userData3.getEmail());
        SkyXploreCharacterActions.createOrUpdateCharacter(getServerPort(), accessToken3, SkyXploreCharacterModel.valid());

        UUID gameId = skyXploreTables(userId, accessToken, userId2, accessToken3, userId3);

        SkyXploreGameActions.exit(getServerPort(), accessToken);

        //Delete account
        AccountActions.deleteAccount(getServerPort(), accessToken, userData.getPassword());

        AwaitilityWrapper.createDefault()
            .until(() -> DatabaseUtil.isGameMarkedForDeletion(gameId))
            .assertTrue("Game is not marked for deletion");
        DatabaseUtil.setMarkedForDeletionAt(gameId, null);

        AwaitilityWrapper.awaitAssert(
            () -> {
                assertThat(DatabaseUtil.getRowCountByValue(userId, "skyxplore", "character", "user_id")).isZero();
                assertThat(DatabaseUtil.getRowCountByValue(userId, "skyxplore", "friendship", "friend_2")).isZero();
                assertThat(DatabaseUtil.getRowCountByValue(userId, "skyxplore", "friend_request", "sender_id")).isZero();
                assertThat(DatabaseUtil.getRowCountByValue(gameId, "skyxplore", "alliance", "game_id")).isZero();
                assertThat(DatabaseUtil.getRowCountByValue(userId, "skyxplore", "game", "host")).isZero();
                assertThat(DatabaseUtil.getRowCountByValue(userId, "skyxplore", "game_save", "user_id")).isZero();
                assertThat(DatabaseUtil.getRowCountByValue(userId, "skyxplore", "player", "user_id")).isZero();
                assertThat(DatabaseUtil.getRowCountByValue(userId, "skyxplore", "setting", "user_id")).isZero();
            },
            120
        );
    }

    private static UUID skyXploreTables(UUID userId, String accessToken, UUID userId2, String accessToken3, UUID userId3) {
        //skyxplore.friend_request
        SkyXploreFriendActions.createFriendRequest(getServerPort(), accessToken, userId2);

        //skyxplore.friendship
        SkyXploreFriendActions.setUpFriendship(getServerPort(), accessToken, accessToken3, userId3);

        SkyXploreFlow.startGame(getServerPort(), new Player(accessToken, userId));

        UUID gameId = SkyXploreSavedGameActions.getSavedGames(getServerPort(), accessToken)
            .getFirst()
            .getGameId();

        DatabaseUtil.insertAlliance(gameId, ALLIANCE_NAME);

        SettingModel setting = SettingModel.builder()
            .location(UUID.randomUUID())
            .type(SettingType.POPULATION_ORDER)
            .data("asd")
            .build();
        SkyXploreSettingActions.createOrUpdate(getServerPort(), accessToken, setting);

        return gameId;
    }
}
