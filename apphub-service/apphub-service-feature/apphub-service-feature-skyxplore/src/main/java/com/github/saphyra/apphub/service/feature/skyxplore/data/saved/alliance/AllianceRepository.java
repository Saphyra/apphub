package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

interface AllianceRepository extends CrudRepository<AllianceEntity, String> {
    List<AllianceEntity> getByGameId(String gameId);

    void deleteByGameId(String gameId);
}
