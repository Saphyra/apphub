package com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.building.production;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SkillType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Production {
    private String resourceDataId;
    private Integer amount;
    private SkillType requiredSkill;
}
