package com.github.saphyra.apphub.api.feature.skyxplore.server.data;

import com.github.saphyra.apphub.api.feature.skyxplore.SkyXploreDataEndpoints;
import com.github.saphyra.apphub.api.feature.skyxplore.model.SkyXploreCharacterModel;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.common_domain.Constants;
import com.github.saphyra.apphub.lib.common_domain.OneParamResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

public interface SkyXploreCharacterDataController {
    @GetMapping(SkyXploreDataEndpoints.SKYXPLORE_GET_CHARACTER_NAME)
    OneParamResponse<String> getCharacterName(@RequestHeader(Constants.ACCESS_TOKEN_HEADER) AccessToken accessToken);

    @PostMapping(SkyXploreDataEndpoints.SKYXPLORE_CREATE_OR_UPDATE_CHARACTER)
    void createOrUpdateCharacter(@RequestBody SkyXploreCharacterModel character, @RequestHeader(Constants.ACCESS_TOKEN_HEADER) AccessToken accessToken);

    @GetMapping(SkyXploreDataEndpoints.SKYXPLORE_CHARACTER_EXISTS)
    OneParamResponse<Boolean> exists(@RequestHeader(Constants.ACCESS_TOKEN_HEADER) AccessToken accessToken);
}
