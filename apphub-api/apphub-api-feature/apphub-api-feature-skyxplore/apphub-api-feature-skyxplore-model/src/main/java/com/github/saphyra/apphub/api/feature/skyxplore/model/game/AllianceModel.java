package com.github.saphyra.apphub.api.feature.skyxplore.model.game;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AllianceModel {
    private UUID allianceId;
    private UUID gameId;
    private String name;
}
