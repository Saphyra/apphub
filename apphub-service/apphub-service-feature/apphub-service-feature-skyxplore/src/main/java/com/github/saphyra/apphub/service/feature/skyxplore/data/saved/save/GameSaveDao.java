package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.common_util.dao.AbstractDao;
import com.github.saphyra.apphub.service.feature.skyxplore.common.DeleteByGameIdDao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class GameSaveDao extends AbstractDao<GameSaveEntity, GameSave, String, GameSaveRepository> implements DeleteByGameIdDao {
    private final UuidConverter uuidConverter;

    GameSaveDao(GameSaveConverter converter, GameSaveRepository repository, UuidConverter uuidConverter) {
        super(converter, repository);
        this.uuidConverter = uuidConverter;
    }

    @Override
    public void deleteByGameId(UUID gameId) {
        repository.deleteByGameId(uuidConverter.convertDomain(gameId));
    }

    public List<GameSave> getByGameId(UUID gameId) {
        return converter.convertEntity(repository.getByGameId(uuidConverter.convertDomain(gameId)));
    }
}
