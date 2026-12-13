package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data;

import com.github.saphyra.apphub.api.feature.skyxplore.model.SkyXploreGameSettings;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.Alliance;
import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.player.Player;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.AllianceFactory;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.filler.DefaultFoodFiller;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.filler.PriorityFillerService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.filler.building.BuildingFiller;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.filler.population.PopulationFillerService;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.filler.solar_system.SolarSystemFiller;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.filler.surface.SurfaceFiller;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.newborn_solar_system.NewbornSolarSystem;
import com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory.data.newborn_solar_system.SolarSystemGenerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameDataFactory {
    private final SolarSystemGenerationService solarSystemGenerationService;
    private final UniverseSizeCalculator universeSizeCalculator;
    private final SolarSystemFiller solarSystemFiller;
    private final SurfaceFiller surfaceFiller;
    private final BuildingFiller buildingFiller;
    private final DefaultFoodFiller defaultFoodFiller;
    private final PopulationFillerService populationFillerService;
    private final PriorityFillerService priorityFillerService;
    private final AllianceFactory allianceFactory;

    public GameData create(UUID gameId, Collection<Player> players, Map<UUID, String> alliances,  SkyXploreGameSettings settings) {
        List<NewbornSolarSystem> newbornSolarSystems = solarSystemGenerationService.generateSolarSystems(players, settings);
        Map<UUID, UUID> playerAllianceMap = players.stream()
            .collect(Collectors.toMap(Player::getPlayerId, Player::getAllianceId, (uuid, _) ->  uuid, HashMap::new));
        Map<UUID, Alliance> allianceMap = allianceFactory.create(alliances, playerAllianceMap);

        GameData gameData = GameData.builder()
            .gameId(gameId)
            .universeSize(universeSizeCalculator.calculate(newbornSolarSystems))
            .alliances(allianceMap)
            .tick(new AtomicLong())
            .build();

        solarSystemFiller.fillNewbornSolarSystems(newbornSolarSystems, gameData, settings);
        surfaceFiller.fillSurfaces(gameData);
        buildingFiller.fillBuildings(gameData);
        defaultFoodFiller.fillDefaultFood(gameData);
        populationFillerService.fillPopulation(gameData);
        priorityFillerService.fillPriorities(gameData);

        return gameData;
    }
}
