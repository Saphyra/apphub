package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

interface GameSaveRepository extends CrudRepository<GameSaveEntity, String> {
    void deleteByGameId(String gameId);

    List<GameSaveEntity> getByGameId(String gameId);
}
