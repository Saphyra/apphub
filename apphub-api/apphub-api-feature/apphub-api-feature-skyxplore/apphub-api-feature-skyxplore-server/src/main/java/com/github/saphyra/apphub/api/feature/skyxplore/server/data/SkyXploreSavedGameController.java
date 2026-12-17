package com.github.saphyra.apphub.api.feature.skyxplore.server.data;

import com.github.saphyra.apphub.api.feature.skyxplore.SkyXploreDataEndpoints;
import com.github.saphyra.apphub.api.feature.skyxplore.response.GameSaveResponse;
import com.github.saphyra.apphub.api.feature.skyxplore.response.SavedGameResponse;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.common_domain.Constants;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.List;
import java.util.UUID;

public interface SkyXploreSavedGameController {
    @GetMapping(SkyXploreDataEndpoints.SKYXPLORE_GET_GAMES)
    List<SavedGameResponse> getSavedGames(@RequestHeader(Constants.ACCESS_TOKEN_HEADER) AccessToken accessToken);

    @DeleteMapping(SkyXploreDataEndpoints.SKYXPLORE_DELETE_GAME)
    void deleteGame(@PathVariable("gameId") UUID gameId, @RequestHeader(Constants.ACCESS_TOKEN_HEADER) AccessToken accessToken);

    //TODO API test
    //TODO role protection test
    @GetMapping(SkyXploreDataEndpoints.SKYXPLORE_GET_GAME_SAVES)
    List<GameSaveResponse> getGameSaves(@PathVariable("gameId") UUID gameId, @RequestHeader(Constants.ACCESS_TOKEN_HEADER) AccessToken accessToken);

    //TODO API test
    //TODO role protection test
    @DeleteMapping(SkyXploreDataEndpoints.SKYXPLORE_DELETE_GAME_SAVE)
    void deleteGameSave(@PathVariable("gameId") UUID gameId, @PathVariable("gameSaveId") UUID gameSaveId, @RequestHeader(Constants.ACCESS_TOKEN_HEADER) AccessToken accessToken);
}
