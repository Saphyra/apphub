package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.priority;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@AllArgsConstructor
@Data
@Builder
@Jacksonized
public class Priority {
    private final UUID priorityId;
    private final UUID location;
    private final PriorityType type;
    private int value;
}
