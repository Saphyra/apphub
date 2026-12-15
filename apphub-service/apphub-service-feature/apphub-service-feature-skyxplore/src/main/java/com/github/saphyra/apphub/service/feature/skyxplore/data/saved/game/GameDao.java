package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game;

import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.common_util.dao.AbstractDao;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.common.DeleteByGameIdDao;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class GameDao extends AbstractDao<GameEntity, GameDto, String, GameRepository> implements DeleteByGameIdDao {
    private final UuidConverter uuidConverter;

    GameDao(GameConverter converter, GameRepository repository, UuidConverter uuidConverter) {
        super(converter, repository);
        this.uuidConverter = uuidConverter;
    }

    public void deleteById(UUID gameId) {
        deleteById(uuidConverter.convertDomain(gameId));
    }

    public List<GameDto> getByHost(UUID userId) {
        return converter.convertEntity(repository.getByHost(uuidConverter.convertDomain(userId)));
    }

    public Optional<GameDto> findById(UUID gameId) {
        return findById(uuidConverter.convertDomain(gameId));
    }

    public GameDto findByIdValidated(UUID gameId) {
        return findById(gameId)
            .orElseThrow(() -> ExceptionFactory.notLoggedException(HttpStatus.NOT_FOUND, ErrorCode.GAME_NOT_FOUND, "Game not found with id " + gameId));
    }

    public List<GameDto> getGamesMarkedForDeletion() {
        return converter.convertEntity(repository.getGamesMarkedForDeletion());
    }

    @Override
    public void deleteByGameId(UUID gameId) {
        deleteById(gameId);
    }
}
