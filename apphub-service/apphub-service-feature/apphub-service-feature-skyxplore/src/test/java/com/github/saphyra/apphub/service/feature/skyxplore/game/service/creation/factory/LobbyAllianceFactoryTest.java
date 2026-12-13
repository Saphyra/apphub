package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory;

import com.github.saphyra.apphub.lib.common_domain.BiWrapper;
import com.github.saphyra.apphub.lib.common_util.collection.CollectionUtils;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.Alliance;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class LobbyAllianceFactoryTest {
    private static final UUID ALLIANCE_ID = UUID.randomUUID();
    private static final UUID PLAYER_ID_1 = UUID.randomUUID();
    private static final UUID PLAYER_ID_2 = UUID.randomUUID();
    private static final String ALLIANCE_NAME = "alliance-name";

    @InjectMocks
    private AllianceFactory underTest;

    @Test
    public void create() {
        Map<UUID, String> alliances = CollectionUtils.singleValueMap(ALLIANCE_ID, ALLIANCE_NAME);
        Map<UUID, UUID> members = CollectionUtils.toMap(
            new BiWrapper<>(PLAYER_ID_1, ALLIANCE_ID),
            new BiWrapper<>(PLAYER_ID_2, null)
        );

        Map<UUID, Alliance> result = underTest.create(alliances, members);

        assertThat(result).containsKeys(ALLIANCE_ID);
        assertThat(result.get(ALLIANCE_ID).getAllianceId()).isEqualTo(ALLIANCE_ID);
        assertThat(result.get(ALLIANCE_ID).getAllianceName()).isEqualTo(ALLIANCE_NAME);
        assertThat(result.get(ALLIANCE_ID).getMembers()).containsExactly(PLAYER_ID_1);
    }
}