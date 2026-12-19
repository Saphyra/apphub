package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.common_util.dao.AbstractDao;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GameSaveDao extends AbstractDao<GameSaveEntity, GameSave, String, GameSaveRepository> {
    private final UuidConverter uuidConverter;

    GameSaveDao(GameSaveConverter converter, GameSaveRepository repository, UuidConverter uuidConverter) {
        super(converter, repository);
        this.uuidConverter = uuidConverter;
    }

    public List<GameSave> getByGameId(UUID gameId) {
        return converter.convertEntity(repository.getByGameId(uuidConverter.convertDomain(gameId)));
    }

    public GameSave findByGameIdAndGameSaveIdValidated(UUID gameId, UUID gameSaveId) {
        return findByGameIdAndGameSaveId(gameId, gameSaveId)
            .orElseThrow(() -> ExceptionFactory.notFound("GameSave not found by gameId " + gameId + " and gameSaveId " + gameSaveId));
    }

    public Optional<GameSave> findByGameIdAndGameSaveId(UUID gameId, UUID gameSaveId) {
        return findById(uuidConverter.convertDomain(gameSaveId))
            .filter(gameSave -> gameSave.getGameId().equals(gameId));
    }
}
