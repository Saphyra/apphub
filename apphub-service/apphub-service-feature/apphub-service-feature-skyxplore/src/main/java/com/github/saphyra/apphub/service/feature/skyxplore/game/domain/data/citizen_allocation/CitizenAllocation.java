package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.citizen_allocation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
@Jacksonized
public class CitizenAllocation {
    private final UUID citizenAllocationId;
    private final UUID citizenId;
    private final UUID processId;
}
