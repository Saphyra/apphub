package com.github.saphyra.apphub.service.feature.skyxplore.data.saved;

import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.lib.common_util.collection.StringStringMap;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@NoArgsConstructor
@Data
public class ProcessDto {
    private UUID processId;
    private ProcessType processType;
    private ProcessStatus status;
    private UUID location;
    private UUID externalReference;
    private Map<String, String> data = new StringStringMap();
}
