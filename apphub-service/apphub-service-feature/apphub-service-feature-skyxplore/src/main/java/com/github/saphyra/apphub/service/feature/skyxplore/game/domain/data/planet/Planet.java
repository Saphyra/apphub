package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.planet;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import lombok.extern.jackson.Jacksonized;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static java.util.Objects.isNull;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Jacksonized
@Slf4j
public class Planet {
    @NonNull
    private final UUID planetId;

    @NonNull
    private final UUID solarSystemId;

    @NonNull
    private final String defaultName;
    @Builder.Default
    private final Map<UUID, String> customNames = new HashMap<>();

    @NonNull
    private final Integer size;

    @NonNull
    private final Double orbitRadius;

    @NonNull
    private final Double orbitSpeed;

    private UUID owner;

    public boolean hasOwner() {
        return !isNull(owner);
    }
}
