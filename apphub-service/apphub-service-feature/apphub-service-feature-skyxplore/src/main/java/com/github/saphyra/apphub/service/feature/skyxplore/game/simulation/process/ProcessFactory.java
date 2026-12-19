package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process;

import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.ProcessDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;

public interface ProcessFactory {
    ProcessType getType();

    Process createFromModel(Game game, ProcessDto model);
}
