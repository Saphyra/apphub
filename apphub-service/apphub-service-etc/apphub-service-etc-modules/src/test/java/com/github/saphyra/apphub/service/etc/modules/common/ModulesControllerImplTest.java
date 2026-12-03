package com.github.saphyra.apphub.service.etc.modules.common;

import com.github.saphyra.apphub.api.etc.modules.model.response.ModuleResponse;
import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.common_domain.OneParamRequest;
import com.github.saphyra.apphub.service.etc.modules.service.FavoriteUpdateService;
import com.github.saphyra.apphub.service.etc.modules.service.ModulesQueryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class ModulesControllerImplTest {
    private static final UUID USER_ID = UUID.randomUUID();
    private static final String CATEGORY = "category";
    private static final String MODULE = "module";

    @Mock
    private FavoriteUpdateService favoriteUpdateService;

    @Mock
    private ModulesQueryService modulesQueryService;

    @InjectMocks
    private ModulesControllerImpl underTest;

    @Mock
    private AccessToken accessToken;

    @Test
    public void getModules() {
        Map<String, List<ModuleResponse>> responseMap = new HashMap<>();
        responseMap.put(CATEGORY, List.of(new ModuleResponse()));
        given(modulesQueryService.getModules(USER_ID, true)).willReturn(responseMap);
        given(accessToken.getUserId()).willReturn(USER_ID);

        Map<String, List<ModuleResponse>> result = underTest.getModules(accessToken, true);

        assertThat(result).isEqualTo(responseMap);
    }

    @Test
    public void setFavorite() {
        Map<String, List<ModuleResponse>> responseMap = new HashMap<>();
        responseMap.put(CATEGORY, List.of(new ModuleResponse()));
        given(modulesQueryService.getModules(USER_ID, false)).willReturn(responseMap);
        given(accessToken.getUserId()).willReturn(USER_ID);

        Map<String, List<ModuleResponse>> result = underTest.setFavorite(accessToken, MODULE, new OneParamRequest<>(true));

        verify(favoriteUpdateService).updateFavorite(USER_ID, MODULE, true);
        assertThat(result).isEqualTo(responseMap);
    }
}