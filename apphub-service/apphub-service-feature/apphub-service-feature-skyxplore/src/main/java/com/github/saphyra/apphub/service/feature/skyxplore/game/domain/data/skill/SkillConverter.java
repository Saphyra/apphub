package com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.skill;

import com.github.saphyra.apphub.api.feature.skyxplore.response.game.citizen.SkillResponse;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class SkillConverter {
    public Map<String, SkillResponse> toResponse(GameData gameData, UUID citizenId) {
        return gameData.getSkills()
            .getByCitizenId(citizenId)
            .stream()
            .collect(Collectors.toMap(skill -> skill.getSkillType().name(), this::toResponse));
    }

    private SkillResponse toResponse(Skill skill) {
        return SkillResponse.builder()
            .experience(skill.getExperience())
            .level(skill.getLevel())
            .nextLevel(skill.getNextLevel())
            .build();
    }
}
