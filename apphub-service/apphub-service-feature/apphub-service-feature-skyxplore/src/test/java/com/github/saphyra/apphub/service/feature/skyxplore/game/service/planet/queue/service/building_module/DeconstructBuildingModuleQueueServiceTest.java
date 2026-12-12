package com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.queue.service.building_module;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.DeconstructionModel;
import com.github.saphyra.apphub.api.feature.skyxplore.model.game.ProcessType;
import com.github.saphyra.apphub.lib.concurrency.ExecutionResult;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.GameCache;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.DeconstructionProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.GameProgressDiff;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.QueueItemType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.building_module.BuildingModule;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.building_module.BuildingModules;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction.Deconstruction;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction.DeconstructionConverter;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction.Deconstructions;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.queue.QueueItem;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.planet.surface.construction_area.common.CancelDeconstructionFacade;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.event_loop.EventLoop;
import com.github.saphyra.apphub.service.feature.skyxplore.game.util.WorkPointsUtil;
import com.github.saphyra.apphub.test.common.CustomAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class DeconstructBuildingModuleQueueServiceTest {
    private static final UUID LOCATION = UUID.randomUUID();
    private static final UUID BUILDING_MODULE_ID = UUID.randomUUID();
    private static final UUID DECONSTRUCTION_ID = UUID.randomUUID();
    private static final Integer REQUIRED_WORK_POINTS = 32;
    private static final Integer CURRENT_WORK_POINTS = 254;
    private static final Integer PRIORITY = 4;
    private static final String DATA_ID = "data-id";
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID GAME_ID = UUID.randomUUID();

    @Mock
    private GameProperties gameProperties;

    @Mock
    private GameCache gameCache;

    @Mock
    private DeconstructionConverter deconstructionConverter;

    @Mock
    private CancelDeconstructionFacade cancelDeconstructionFacade;

    @Mock
    private WorkPointsUtil workPointsUtil;

    @InjectMocks
    private DeconstructBuildingModuleQueueService underTest;

    @Mock
    private GameData gameData;

    @Mock
    private Deconstructions deconstructions;

    @Mock
    private Deconstruction deconstruction;

    @Mock
    private BuildingModules buildingModules;

    @Mock
    private BuildingModule buildingModule;

    @Mock
    private Game game;

    @Mock
    private EventLoop eventLoop;

    @Mock
    private GameProgressDiff gameProgressDiff;

    @Mock
    private DeconstructionModel deconstructionModel;

    @Mock
    private DeconstructionProperties deconstructionProperties;

    @Test
    void getType() {
        assertThat(underTest.getType()).isEqualTo(QueueItemType.DECONSTRUCT_BUILDING_MODULE);
    }

    @Test
    void getQueue() {
        given(gameData.getDeconstructions()).willReturn(deconstructions);
        given(deconstructions.stream()).willReturn(Stream.of(deconstruction));
        given(gameData.getBuildingModules()).willReturn(buildingModules);
        given(deconstruction.getExternalReference()).willReturn(BUILDING_MODULE_ID);
        given(buildingModules.findById(BUILDING_MODULE_ID)).willReturn(Optional.of(buildingModule));
        given(buildingModules.findByIdValidated(BUILDING_MODULE_ID)).willReturn(buildingModule);
        given(deconstruction.getDeconstructionId()).willReturn(DECONSTRUCTION_ID);
        given(gameProperties.getDeconstruction()).willReturn(deconstructionProperties);
        given(deconstructionProperties.getRequiredWorkPoints()).willReturn(REQUIRED_WORK_POINTS);
        given(workPointsUtil.getCompletedWorkPoints(gameData, DECONSTRUCTION_ID, ProcessType.DECONSTRUCT_BUILDING_MODULE)).willReturn(CURRENT_WORK_POINTS);
        given(deconstruction.getPriority()).willReturn(PRIORITY);
        given(buildingModule.getDataId()).willReturn(DATA_ID);

        CustomAssertions.singleListAssertThat(underTest.getQueue(gameData, LOCATION))
            .returns(DECONSTRUCTION_ID, QueueItem::getItemId)
            .returns(QueueItemType.DECONSTRUCT_BUILDING_MODULE, QueueItem::getType)
            .returns(REQUIRED_WORK_POINTS, QueueItem::getRequiredWorkPoints)
            .returns(CURRENT_WORK_POINTS, QueueItem::getCurrentWorkPoints)
            .returns(PRIORITY, QueueItem::getPriority)
            .returns(Map.of("dataId", DATA_ID), QueueItem::getData);
    }

    @Test
    void setPriority() {
        given(gameCache.findByUserIdValidated(USER_ID)).willReturn(game);
        given(game.getData()).willReturn(gameData);
        given(gameData.getDeconstructions()).willReturn(deconstructions);
        given(deconstructions.findByIdValidated(DECONSTRUCTION_ID)).willReturn(deconstruction);
        given(game.getEventLoop()).willReturn(eventLoop);
        given(eventLoop.processWithWait(any())).willAnswer(invocation -> {
            invocation.getArgument(0, Runnable.class).run();
            return ExecutionResult.success(null);
        });
        given(game.getProgressDiff()).willReturn(gameProgressDiff);
        given(gameData.getGameId()).willReturn(GAME_ID);
        given(deconstructionConverter.toModel(GAME_ID, deconstruction)).willReturn(deconstructionModel);

        underTest.setPriority(USER_ID, LOCATION, DECONSTRUCTION_ID, PRIORITY);

        then(deconstruction).should().setPriority(PRIORITY);
        then(gameProgressDiff).should().save(deconstructionModel);
    }

    @Test
    void cancel() {
        underTest.cancel(USER_ID, LOCATION, DECONSTRUCTION_ID);

        then(cancelDeconstructionFacade).should().cancelDeconstructionOfBuildingModule(USER_ID, DECONSTRUCTION_ID);
    }
}