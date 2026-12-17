package com.github.saphyra.apphub.api.feature.skyxplore.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class GameSaveResponse {
    private UUID gameId;
    private UUID gameSaveId;
    private LocalDateTime savedAt;
}
