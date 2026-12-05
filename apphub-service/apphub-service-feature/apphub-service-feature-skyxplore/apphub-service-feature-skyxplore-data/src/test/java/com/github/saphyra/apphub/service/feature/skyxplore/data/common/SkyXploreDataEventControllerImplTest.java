package com.github.saphyra.apphub.service.feature.skyxplore.data.common;

import com.github.saphyra.apphub.service.feature.skyxplore.data.save_game.GameCleanupService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class SkyXploreDataEventControllerImplTest {
    @Mock
    private GameCleanupService gameCleanupService;

    @InjectMocks
    private SkyXploreDataEventControllerImpl underTest;

    @Test
    public void deleteGames() {
        underTest.deleteGamesMarkedForDeletion();

        verify(gameCleanupService).deleteMarkedGames();
    }
}