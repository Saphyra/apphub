package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance;

import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.common_util.dao.AbstractDao;
import com.github.saphyra.apphub.service.feature.skyxplore.common.DeleteByGameIdDao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class AllianceDao extends AbstractDao<AllianceEntity, Alliance, String, AllianceRepository> implements DeleteByGameIdDao {
    private final UuidConverter uuidConverter;

    AllianceDao(AllianceConverter converter, AllianceRepository repository, UuidConverter uuidConverter) {
        super(converter, repository);
        this.uuidConverter = uuidConverter;
    }

    public List<Alliance> getByGameId(UUID gameId) {
        return converter.convertEntity(repository.getByGameId(gameId.toString()));
    }

    @Override
    public void deleteByGameId(UUID gameId) {
        repository.deleteByGameId(uuidConverter.convertDomain(gameId));
    }
}
