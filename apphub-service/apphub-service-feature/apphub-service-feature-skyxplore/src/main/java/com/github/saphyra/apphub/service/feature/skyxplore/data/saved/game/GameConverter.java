package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game;

import com.github.saphyra.apphub.lib.common_util.DateTimeConverter;
import com.github.saphyra.apphub.lib.common_util.converter.ConverterBase;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@SuppressWarnings("ALL")
@Component
@RequiredArgsConstructor
public class GameConverter extends ConverterBase<GameEntity, GameDto> {
    private final UuidConverter uuidConverter;
    private final DateTimeConverter dateTimeConverter;

    @Override
    protected GameDto processEntityConversion(GameEntity entity) {
        return GameDto.builder()
            .gameId(uuidConverter.convertEntity(entity.getGameId()))
            .name(entity.getName())
            .host(uuidConverter.convertEntity(entity.getHost()))
            .markedForDeletion(Boolean.TRUE.equals(entity.getMarkedForDeletion()))
            .markedForDeletionAt(dateTimeConverter.convertToLocalDateTime(entity.getMarkedForDeletionAt()))
            .build();
    }

    @Override
    protected GameEntity processDomainConversion(GameDto game) {
        return GameEntity.builder()
            .gameId(uuidConverter.convertDomain(game.getGameId()))
            .name(game.getName())
            .host(uuidConverter.convertDomain(game.getHost()))
            .markedForDeletion(game.isMarkedForDeletion())
            .markedForDeletionAt(dateTimeConverter.convertDomain(game.getMarkedForDeletionAt()))
            .build();
    }

    public GameDto toDto(Game game) {
        return GameDto.builder()
            .gameId(game.getGameId())
            .host(game.getHost())
            .name(game.getGameName())
            .markedForDeletion(false)
            .markedForDeletionAt(null)
            .build();
    }
}
