package com.github.saphyra.apphub.api.feature.skyxplore.data.server;

import com.github.saphyra.apphub.api.feature.skyxplore.GenericSkyXploreEndpoints;
import org.springframework.web.bind.annotation.PostMapping;

public interface SkyXploreDataEventController {
    @PostMapping(GenericSkyXploreEndpoints.EVENT_SKYXPLORE_DELETE_GAMES)
    void deleteGamesMarkedForDeletion();
}
