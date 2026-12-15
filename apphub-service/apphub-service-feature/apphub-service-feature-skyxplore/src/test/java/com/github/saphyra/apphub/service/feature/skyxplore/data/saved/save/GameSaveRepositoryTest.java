package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import com.github.saphyra.apphub.lib.test.repository.RepositoryTestConfiguration;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = RepositoryTestConfiguration.class)
@ActiveProfiles("test")
class GameSaveRepositoryTest {
    private static final String GAME_SAVE_ID_1 = "game-save-id-1";
    private static final String GAME_SAVE_ID_2 = "game-save-id-2";
    private static final String GAME_ID_1 = "game-id-1";
    private static final String GAME_ID_2 = "game-id-2";

    @Autowired
    private GameSaveRepository underTest;

    @AfterEach
    public void clear() {
        underTest.deleteAll();
    }

    @Test
    @Transactional
    void deleteByGameId() {
        GameSaveEntity entity1 = GameSaveEntity.builder()
            .gameSaveId(GAME_SAVE_ID_1)
            .gameId(GAME_ID_1)
            .build();
        GameSaveEntity entity2 = GameSaveEntity.builder()
            .gameSaveId(GAME_SAVE_ID_2)
            .gameId(GAME_ID_2)
            .build();

        underTest.saveAll(List.of(entity1, entity2));

        underTest.deleteByGameId(GAME_ID_1);

        assertThat(underTest.findAll()).containsExactly(entity2);
    }

    @Test
    void getByGameId() {
        GameSaveEntity entity1 = GameSaveEntity.builder()
            .gameSaveId(GAME_SAVE_ID_1)
            .gameId(GAME_ID_1)
            .build();
        GameSaveEntity entity2 = GameSaveEntity.builder()
            .gameSaveId(GAME_SAVE_ID_2)
            .gameId(GAME_ID_2)
            .build();

        underTest.saveAll(List.of(entity1, entity2));

        assertThat(underTest.getByGameId(GAME_ID_1)).containsExactly(entity1);
    }
}