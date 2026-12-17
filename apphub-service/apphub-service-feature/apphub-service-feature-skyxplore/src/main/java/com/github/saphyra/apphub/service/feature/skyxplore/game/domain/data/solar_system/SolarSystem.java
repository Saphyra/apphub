package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.solar_system;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Jacksonized
public class SolarSystem {
    private final UUID solarSystemId;
    private final int radius;
    private final String defaultName;

    @Builder.Default
    private final Map<UUID, String> customNames = new HashMap<>();
}
