package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.game;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Data
@Builder
public class GameDto {
    private final UUID gameId;
    private final UUID host;
    private final String name;
    private boolean markedForDeletion;
    private LocalDateTime markedForDeletionAt;
}
