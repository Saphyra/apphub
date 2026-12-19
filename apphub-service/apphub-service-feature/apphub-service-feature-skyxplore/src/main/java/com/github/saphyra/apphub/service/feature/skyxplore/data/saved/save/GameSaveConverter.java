package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import com.github.saphyra.apphub.lib.common_util.DateTimeConverter;
import com.github.saphyra.apphub.lib.common_util.converter.ConverterBase;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class GameSaveConverter extends ConverterBase<GameSaveEntity, GameSave> {
    private final UuidConverter uuidConverter;
    private final DateTimeConverter dateTimeConverter;

    @Override
    protected GameSaveEntity processDomainConversion(GameSave domain) {
        return GameSaveEntity.builder()
            .gameId(uuidConverter.convertDomain(domain.getGameId()))
            .userId(uuidConverter.convertDomain(domain.getUserId()))
            .gameSaveId(uuidConverter.convertDomain(domain.getGameSaveId()))
            .savedAt(dateTimeConverter.convertDomain(domain.getSavedAt()))
            .storedFileId(uuidConverter.convertDomain(domain.getStoredFileId()))
            .build();
    }

    @Override
    protected GameSave processEntityConversion(GameSaveEntity entity) {
        return GameSave.builder()
            .gameId(uuidConverter.convertEntity(entity.getGameId()))
            .userId(uuidConverter.convertEntity(entity.getUserId()))
            .gameSaveId(uuidConverter.convertEntity(entity.getGameSaveId()))
            .savedAt(dateTimeConverter.convertToLocalDateTime(entity.getSavedAt()))
            .storedFileId(uuidConverter.convertEntity(entity.getStoredFileId()))
            .build();
    }
}
