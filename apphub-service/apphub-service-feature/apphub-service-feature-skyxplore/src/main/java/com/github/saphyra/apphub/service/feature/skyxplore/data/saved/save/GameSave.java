package com.github.saphyra.apphub.service.feature.skyxplore.data.saved.save;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Data
@Builder
public class GameSave {
    private final UUID gameSaveId;
    private final UUID userId;
    private final UUID gameId;
    private final LocalDateTime savedAt;
    private final UUID storedFileId;
}
