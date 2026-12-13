package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.service;

import com.github.saphyra.apphub.api.feature.skyxplore.model.data.setting.SettingModel;
import com.github.saphyra.apphub.api.feature.skyxplore.model.data.setting.SettingType;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.Setting;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.SettingDao;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.dao.SettingFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.service.CreateOrUpdateSettingService;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.setting.service.SettingValidator;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class CreateOrUpdateSettingServiceTest {
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID GAME_ID = UUID.randomUUID();
    private static final UUID LOCATION = UUID.randomUUID();
    private static final Object DATA = "data";
    private static final String STRINGIFIED_DATA = "stringified-data";

    @Mock
    private SettingValidator settingValidator;

    @Mock
    private GameCache gameCache;

    @Mock
    private SettingDao settingDao;

    @Mock
    private SettingFactory settingFactory;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private CreateOrUpdateSettingService underTest;

    @Mock
    private SettingModel settingModel;

    @Mock
    private Setting setting;

    @Mock
    private Game game;

    @BeforeEach
    void setUp() {
        given(gameCache.findByUserIdValidated(USER_ID)).willReturn(game);
        given(game.getGameId()).willReturn(GAME_ID);
        given(settingModel.getType()).willReturn(SettingType.POPULATION_ORDER);
        given(settingModel.getLocation()).willReturn(LOCATION);
        given(settingModel.getData()).willReturn(DATA);
    }

    @AfterEach
    void validate() {
        then(settingValidator).should().validate(settingModel);
        then(setting).should().setData(STRINGIFIED_DATA);
        then(settingDao).should().save(setting);
    }

    @Test
    void create() {
        given(settingDao.findByUserIdAndGameIdAndTypeAndLocation(USER_ID, GAME_ID, SettingType.POPULATION_ORDER, LOCATION)).willReturn(Optional.empty());
        given(settingFactory.create(GAME_ID, USER_ID, SettingType.POPULATION_ORDER, LOCATION)).willReturn(setting);
        given(objectMapper.writeValueAsString(DATA)).willReturn(STRINGIFIED_DATA);

        underTest.createOrUpdate(USER_ID, settingModel);
    }

    @Test
    void update() {
        given(settingDao.findByUserIdAndGameIdAndTypeAndLocation(USER_ID, GAME_ID, SettingType.POPULATION_ORDER, LOCATION)).willReturn(Optional.of(setting));
        given(objectMapper.writeValueAsString(DATA)).willReturn(STRINGIFIED_DATA);

        underTest.createOrUpdate(USER_ID, settingModel);
    }
}