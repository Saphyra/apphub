package com.github.saphyra.apphub.service.feature.skyxplore.data.character;

import com.github.saphyra.apphub.api.feature.skyxplore.model.SkyXploreCharacterModel;
import com.github.saphyra.apphub.api.feature.skyxplore.server.data.SkyXploreCharacterDataController;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.common_domain.OneParamResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.dao.CharacterDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.character.service.creation.CharacterCreationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class CharacterDataControllerImpl implements SkyXploreCharacterDataController {
    private final CharacterCreationService characterCreationService;
    private final CharacterDao characterDao;

    @Override
    public OneParamResponse<String> getCharacterName(AccessToken accessToken) {
        String result = characterDao.findByIdValidated(accessToken.getUserId())
            .getName();
        return new OneParamResponse<>(result);
    }

    @Override
    public void createOrUpdateCharacter(SkyXploreCharacterModel character, AccessToken accessToken) {
        log.info("Creating or updating SkyXplore character for user {}", accessToken.getUserId());
        characterCreationService.create(accessToken.getUserId(), character);
    }

    @Override
    public OneParamResponse<Boolean> exists(AccessToken accessToken) {
        log.info("Checking if character exists for user {}", accessToken.getUserId());
        return new OneParamResponse<>(characterDao.exists(accessToken.getUserId()));
    }
}
