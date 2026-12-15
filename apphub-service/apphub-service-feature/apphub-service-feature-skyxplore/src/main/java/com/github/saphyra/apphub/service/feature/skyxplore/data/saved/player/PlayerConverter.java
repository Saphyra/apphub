package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.PlayerModel;
import com.github.saphyra.apphub.lib.common_util.converter.ConverterBase;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@SuppressWarnings("ClassEscapesDefinedScope")
@Component
@RequiredArgsConstructor
@Slf4j
public class PlayerConverter extends ConverterBase<PlayerEntity, Player> {
    private final UuidConverter uuidConverter;

    @Override
    protected Player processEntityConversion(PlayerEntity entity) {
        return Player.builder()
            .playerId(uuidConverter.convertEntity(entity.getPlayerId()))
            .gameId(uuidConverter.convertEntity(entity.getGameId()))
            .userId(uuidConverter.convertEntity(entity.getUserId()))
            .allianceId(uuidConverter.convertEntity(entity.getAllianceId()))
            .playerName(entity.getPlayerName())
            .ai(entity.isAi())
            .build();
    }

    @Override
    protected PlayerEntity processDomainConversion(Player player) {
        return PlayerEntity.builder()
            .playerId(uuidConverter.convertDomain(player.getPlayerId()))
            .gameId(uuidConverter.convertDomain(player.getGameId()))
            .userId(uuidConverter.convertDomain(player.getUserId()))
            .allianceId(uuidConverter.convertDomain(player.getAllianceId()))
            .playerName(player.getPlayerName())
            .ai(player.isAi())
            .build();
    }

    public PlayerModel toModel(Player player) {
        return PlayerModel.builder()
            .playerId(player.getPlayerId())
            .gameId(player.getGameId())
            .userId(player.getUserId())
            .playerName(player.getPlayerName())
            .allianceId(player.getAllianceId())
            .ai(player.isAi())
            .build();
    }
}
