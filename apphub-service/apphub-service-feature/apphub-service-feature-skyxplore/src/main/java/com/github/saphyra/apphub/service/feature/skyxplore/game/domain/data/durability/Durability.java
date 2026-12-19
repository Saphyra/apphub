package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.durability;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@AllArgsConstructor
@Data
@Builder
@Jacksonized
public class Durability {
    @NonNull
    private final UUID durabilityId;

    @NonNull
    private final UUID externalReference;

    @NonNull
    private final Integer maxHitPoints;

    @NonNull
    private Integer currentHitPoints;
}
