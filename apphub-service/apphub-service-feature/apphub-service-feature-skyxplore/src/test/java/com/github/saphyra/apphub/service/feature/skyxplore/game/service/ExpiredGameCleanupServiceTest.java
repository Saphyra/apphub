package com.github.saphyra.apphub.service.feature.skyxplore.game.service;

import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.config.SkyXploreProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ExpiredGameCleanupServiceTest {
    private static final LocalDateTime CURRENT_DATE = LocalDateTime.now();
    private static final Integer ABANDONED_GAME_EXPIRATION_SECONDS = 324;
    @Mock
    private GameCache gameCache;

    @Mock
    private DateTimeUtil dateTimeUtil;

    @Mock
    private SkyXploreProperties configuration;

    @InjectMocks
    private ExpiredGameCleanupService underTest;

    @Mock
    private Game gameWithConnectedPlayers;

    @Mock
    private Game gameNotExpired;

    @Mock
    private Game gameExpired;

    @Mock
    private Game gameWithNoExpirationSet;

    @Test
    public void cleanUp() {
        given(dateTimeUtil.getCurrentDateTime()).willReturn(CURRENT_DATE);

        given(gameCache.getAll()).willReturn(Arrays.asList(gameWithConnectedPlayers, gameNotExpired, gameExpired, gameWithNoExpirationSet));
        given(gameWithConnectedPlayers.getConnectedPlayers()).willReturn(Arrays.asList(UUID.randomUUID()));
        given(gameNotExpired.getExpiresAt()).willReturn(CURRENT_DATE.plusSeconds(1));
        given(gameExpired.getExpiresAt()).willReturn(CURRENT_DATE.minusSeconds(1));

        given(configuration.getAbandonedGameExpirationSeconds()).willReturn(ABANDONED_GAME_EXPIRATION_SECONDS);

        underTest.cleanUp();


        verify(gameNotExpired, times(0)).setExpiresAt(any());
        verify(gameWithConnectedPlayers, times(0)).setExpiresAt(any());
        verify(gameWithNoExpirationSet).setExpiresAt(CURRENT_DATE.plusSeconds(ABANDONED_GAME_EXPIRATION_SECONDS));

        verify(gameCache).delete(gameExpired);
        verify(gameCache, times(0)).delete(gameWithConnectedPlayers);
        verify(gameCache, times(0)).delete(gameNotExpired);
        verify(gameCache, times(0)).delete(gameWithNoExpirationSet);
    }
}