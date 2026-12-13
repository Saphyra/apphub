package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Alliance {
    private final UUID allianceId;
    private final String allianceName;
    private final List<UUID> members; // List<PlayerId>
}
