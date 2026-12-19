package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.skill;

import com.github.saphyra.apphub.service.feature.skyxplore.data.gamedata.SkillType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
@Jacksonized
public class Skill {
    private final UUID skillId;
    private final UUID citizenId;
    private final SkillType skillType;
    private Integer level;
    private Integer experience;
    private Integer nextLevel;

    public void increaseExperience(int experience) {
        this.experience += experience;
    }

    public void increaseLevel() {
        this.level += 1;
    }
}
