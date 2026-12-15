package com.github.saphyra.apphub.api.feature.skyxplore.model.game;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class PlayerModel {
    private UUID playerId;
    private UUID gameId;
    private UUID userId;
    private UUID allianceId;
    private String playerName;
    private Boolean ai;
}
