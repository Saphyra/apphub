package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.deconstruction;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Jacksonized
public class Deconstruction {
    @NonNull
    private final UUID deconstructionId;

    @NonNull
    private final UUID externalReference;

    @NonNull
    private final UUID location;

    private int priority;
}
