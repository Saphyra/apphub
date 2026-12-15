package com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation;

import com.github.saphyra.apphub.api.feature.skyxplore.model.SkyXploreGameSettings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder(toBuilder = true)
//TODO Not an API model, move to service
public class SkyXploreGameCreationRequest {
    private UUID host;
    private Map<UUID, UUID> players; //<UserId, AllianceId>
    private List<AiPlayer> ais;
    private Map<UUID, String> alliances; //<AllianceId, AllianceName>
    private SkyXploreGameSettings settings;
    private String gameName;
}
