package com.github.saphyra.apphub.api.feature.skyxplore.model.game;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor
@Data
//TODO delete with descendants
public class GameItem {
    private UUID id;
    private UUID gameId;
    private GameItemType type;
}
