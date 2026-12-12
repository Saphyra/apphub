package com.github.saphyra.apphub.service.feature.skyxplore.game.common;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.CoordinateModel;
import com.github.saphyra.apphub.api.feature.skyxplore.model.game.LineModel;
import com.github.saphyra.apphub.lib.geometry.Line;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
//TODO check usage
public class LineModelWrapper {
    private LineModel model;
    private Line line;

    private CoordinateModel a;
    private CoordinateModel b;
}
