package com.github.saphyra.apphub.api.feature.skyxplore.model.game;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.UUID;

@NoArgsConstructor
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
//TODO make it independent from GameItem
public class PlayerModel extends GameItem {
    private UUID userId;
    private UUID allianceId;
    private String username;
    private Boolean ai;
}
