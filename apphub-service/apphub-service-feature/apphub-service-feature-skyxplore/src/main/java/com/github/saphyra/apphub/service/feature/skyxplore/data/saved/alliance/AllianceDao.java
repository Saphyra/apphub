package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance;

import com.github.saphyra.apphub.lib.common_util.dao.AbstractDao;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
//TODO implement
public class AllianceDao extends AbstractDao<AllianceEntity, Alliance, String, AllianceRepository> {
    AllianceDao(AllianceConverter converter, AllianceRepository repository) {
        super(converter, repository);
    }

    public List<Alliance> getByGameId(UUID gameId) {
        return null;
    }
}
