package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage_setting;

import com.github.saphyra.apphub.api.feature.skyxplore.model.StorageSettingApiModel;
import com.github.saphyra.apphub.api.feature.skyxplore.model.game.StorageSettingModel;
import com.github.saphyra.apphub.lib.concurrency.ExecutionResult;
import com.github.saphyra.apphub.lib.concurrency.FutureWrapper;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameProgressDiff;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.planet.Planet;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.planet.Planets;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.storage_setting.StorageSetting;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.storage_setting.StorageSettingConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.storage_setting.StorageSettings;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.storage_setting.query.StorageSettingsResponseQueryService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.event_loop.EventLoop;
import com.github.saphyra.apphub.test.common.ExceptionValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
public class StorageSettingEditionServiceTest {
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID STORAGE_SETTING_ID = UUID.randomUUID();
    private static final int PRIORITY = 2;
    private static final int TARGET_AMOUNT = 2456;
    private static final UUID GAME_ID = UUID.randomUUID();
    private static final UUID PLANET_ID = UUID.randomUUID();

    @Mock
    private GameCache gameCache;

    @Mock
    private StorageSettingsModelValidator storageSettingsModelValidator;

    @Mock
    private StorageSettingConverter storageSettingConverter;

    @Mock
    private StorageSettingsResponseQueryService storageSettingsResponseQueryService;

    @InjectMocks
    private StorageSettingEditionService underTest;

    @Mock
    private Game game;

    @Mock
    private GameData gameData;

    @Mock
    private StorageSettingApiModel request;

    @Mock
    private StorageSettingApiModel response;

    @Mock
    private GameProgressDiff progressDiff;

    @Mock
    private EventLoop eventLoop;

    @Mock
    private ExecutionResult<List<StorageSettingApiModel>> executionResult;

    @Mock
    private FutureWrapper<List<StorageSettingApiModel>> future;

    @Mock
    private StorageSettings storageSettings;

    @Mock
    private StorageSetting storageSetting;

    @Mock
    private StorageSettingModel model;

    @Mock
    private Planets planets;

    @Mock
    private Planet planet;

    @Captor
    private ArgumentCaptor<Callable<List<StorageSettingApiModel>>> argumentCaptor;

    @Test
    public void forbiddenOperation() throws Exception {
        given(gameCache.findByUserIdValidated(USER_ID)).willReturn(game);
        given(game.getData()).willReturn(gameData);
        given(game.getEventLoop()).willReturn(eventLoop);
        //noinspection unchecked
        given(eventLoop.processWithResponse(any(Callable.class))).willReturn(future);
        given(future.get()).willReturn(executionResult);
        given(executionResult.getOrThrow()).willReturn(List.of(response));

        given(request.getStorageSettingId()).willReturn(STORAGE_SETTING_ID);

        given(gameData.getStorageSettings()).willReturn(storageSettings);
        given(storageSettings.findByStorageSettingIdValidated(STORAGE_SETTING_ID)).willReturn(storageSetting);
        given(storageSetting.getLocation()).willReturn(PLANET_ID);

        given(gameData.getPlanets()).willReturn(planets);
        given(planets.findByIdValidated(PLANET_ID)).willReturn(planet);
        given(planet.getOwner()).willReturn(UUID.randomUUID());

        List<StorageSettingApiModel> result = underTest.edit(USER_ID, request);

        then(eventLoop).should().processWithResponse(argumentCaptor.capture());
        ExceptionValidator.validateForbiddenOperation(() -> argumentCaptor.getValue().call());

        then(storageSettingsModelValidator).should().validate(request);
    }

    @Test
    public void edit() throws Exception {
        given(gameCache.findByUserIdValidated(USER_ID)).willReturn(game);
        given(game.getData()).willReturn(gameData);
        given(game.getGameId()).willReturn(GAME_ID);
        given(game.getEventLoop()).willReturn(eventLoop);
        //noinspection unchecked
        given(eventLoop.processWithResponse(any(Callable.class))).willReturn(future);
        given(future.get()).willReturn(executionResult);
        given(executionResult.getOrThrow()).willReturn(List.of(response));

        given(request.getStorageSettingId()).willReturn(STORAGE_SETTING_ID);
        given(request.getPriority()).willReturn(PRIORITY);
        given(request.getTargetAmount()).willReturn(TARGET_AMOUNT);

        given(gameData.getStorageSettings()).willReturn(storageSettings);
        given(storageSettings.findByStorageSettingIdValidated(STORAGE_SETTING_ID)).willReturn(storageSetting);
        given(storageSettingConverter.toModel(GAME_ID, storageSetting)).willReturn(model);
        given(storageSetting.getLocation()).willReturn(PLANET_ID);
        given(storageSettingsResponseQueryService.getStorageSettings(USER_ID, PLANET_ID)).willReturn(List.of(response));
        given(game.getProgressDiff()).willReturn(progressDiff);

        given(gameData.getPlanets()).willReturn(planets);
        given(planets.findByIdValidated(PLANET_ID)).willReturn(planet);
        given(planet.getOwner()).willReturn(USER_ID);

        List<StorageSettingApiModel> result = underTest.edit(USER_ID, request);

        then(eventLoop).should().processWithResponse(argumentCaptor.capture());
        argumentCaptor.getValue()
            .call();

        then(storageSettingsModelValidator).should().validate(request);
        then(storageSetting).should().setPriority(PRIORITY);
        then(storageSetting).should().setTargetAmount(TARGET_AMOUNT);
        then(progressDiff).should().save(model);
        assertThat(result).containsExactly(response);
    }
}