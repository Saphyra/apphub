package com.github.saphyra.apphub.service.feature.skyxplore.game.service.creation.factory;

import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.alliance.Alliance;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class AllianceFactory {
    /**
     * @param alliances <AllianceId, AllianceName>
     * @param members   <UserId, AllianceId>
     */
    public Map<UUID, Alliance> create(Map<UUID, String> alliances, Map<UUID, UUID> members) {
        log.info("Generating alliances...");
        return alliances.entrySet()
            .stream()
            .map(alliance -> Alliance.builder()
                .allianceId(alliance.getKey())
                .allianceName(alliance.getValue())
                .members(getMembers(alliance.getKey(), members))
                .build()
            )
            .collect(Collectors.toMap(Alliance::getAllianceId, Function.identity()));
    }

    private List<UUID> getMembers(UUID alliance, Map<UUID, UUID> members) {
        return members.entrySet()
            .stream()
            .filter(entry -> alliance.equals(entry.getValue()))
            .map(Map.Entry::getKey)
            .toList();
    }
}
