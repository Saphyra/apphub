package com.github.saphyra.apphub.service.etc.modules.common;

import com.github.saphyra.apphub.api.etc.modules.model.response.ModuleResponse;
import com.github.saphyra.apphub.api.etc.modules.server.ModulesController;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.common_domain.OneParamRequest;
import com.github.saphyra.apphub.service.etc.modules.service.FavoriteUpdateService;
import com.github.saphyra.apphub.service.etc.modules.service.ModulesQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
class ModulesControllerImpl implements ModulesController {
    private final FavoriteUpdateService favoriteUpdateService;
    private final ModulesQueryService modulesQueryService;

    @Override
    public Map<String, List<ModuleResponse>> getModules(AccessToken accessToken, boolean mobileClient) {
        log.info("Querying available modules for user {}, mobileClient: {}", accessToken.getUserId(), mobileClient);
        Map<String, List<ModuleResponse>> result = modulesQueryService.getModules(accessToken.getUserId(), mobileClient);
        log.info("Available modules for user {}: {}", accessToken.getUserId(), result);
        return result;
    }

    @Override
    public Map<String, List<ModuleResponse>> setFavorite(AccessToken accessToken, String module, OneParamRequest<Boolean> favorite) {
        log.info("Setting favorite status of module {} for user {}", module, accessToken.getUserId());
        favoriteUpdateService.updateFavorite(accessToken.getUserId(), module, favorite.getValue());
        return modulesQueryService.getModules(accessToken.getUserId(), false);
    }
}
