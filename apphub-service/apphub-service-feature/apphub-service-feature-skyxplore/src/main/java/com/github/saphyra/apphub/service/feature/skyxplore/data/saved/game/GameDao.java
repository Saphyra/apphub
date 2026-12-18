package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game;

import com.github.saphyra.apphub.lib.common_domain.DeleteByUserIdDao;
import com.github.saphyra.apphub.lib.common_domain.ErrorCode;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.common_util.dao.AbstractDao;
import com.github.saphyra.apphub.lib.exception.ExceptionFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.common.DeleteByGameIdDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@Slf4j
public class GameDao extends AbstractDao<GameEntity, GameDto, String, GameRepository> implements DeleteByGameIdDao, DeleteByUserIdDao {
    private final UuidConverter uuidConverter;
    private final DateTimeUtil dateTimeUtil;

    GameDao(GameConverter converter, GameRepository repository, UuidConverter uuidConverter, DateTimeUtil dateTimeUtil) {
        super(converter, repository);
        this.uuidConverter = uuidConverter;
        this.dateTimeUtil = dateTimeUtil;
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

    @Override
    public void deleteByUserId(UUID userId) {
        getByHost(userId)
            .forEach(gameDto -> {
                log.info("Host of game {} is deleted. Marking game for deletion.", gameDto.getGameId());
                gameDto.setMarkedForDeletion(true);
                gameDto.setMarkedForDeletionAt(dateTimeUtil.getCurrentDateTime());
                save(gameDto);
            });
    }
}
