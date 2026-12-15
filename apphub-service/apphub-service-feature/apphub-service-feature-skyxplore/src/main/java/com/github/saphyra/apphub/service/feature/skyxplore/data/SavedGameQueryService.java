package com.github.saphyra.apphub.service.feature.skyxplore.data;

import com.github.saphyra.apphub.api.feature.skyxplore.response.SavedGameResponse;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game.GameDto;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.PlayerDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSave;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save.GameSaveDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
class SavedGameQueryService {
    private final GameDao gameDao;
    private final PlayerDao playerDao;
    private final DateTimeUtil dateTimeUtil;
    private final GameSaveDao gameSaveDao;

    List<SavedGameResponse> getSavedGames(UUID userId) {
        return gameDao.getByHost(userId)
            .stream()
            .filter(gameDto -> !gameDto.isMarkedForDeletion())
            .map(gameDto -> SavedGameResponse.builder()
                .gameId(gameDto.getGameId())
                .gameName(gameDto.getName())
                .players(getPlayers(gameDto))
                .lastPlayed(getDateOfLastSave(gameDto.getGameId()))
                .build())
            .collect(Collectors.toList());
    }

    private Long getDateOfLastSave(UUID gameId) {
        return gameSaveDao.getByGameId(gameId)
            .stream()
            .map(GameSave::getSavedAt)
            .mapToLong(dateTimeUtil::toEpochMillis)
            .max()
            .orElse(0L);
    }

    private String getPlayers(GameDto gameModel) {
        return playerDao.getByGameId(gameModel.getGameId())
            .stream()
            .filter(playerModel -> !playerModel.isAi())
            .filter(playerModel -> !gameModel.getHost().equals(playerModel.getUserId()))
            .map(Player::getPlayerName)
            .sorted(String::compareTo)
            .collect(Collectors.joining(", "));
    }
}
