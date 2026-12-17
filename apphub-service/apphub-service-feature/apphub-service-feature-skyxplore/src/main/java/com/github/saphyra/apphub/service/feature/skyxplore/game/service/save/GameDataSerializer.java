package com.github.saphyra.apphub.service.feature.skyxplore.game.service.save;

import com.github.saphyra.apphub.api.feature.skyxplore.model.game.ProcessModel;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.Game;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.GameData;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.Process;
import com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process.ProcessFactory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GameDataSerializer {
    private final ObjectMapper objectMapper;
    private final List<ProcessFactory> processFactories;

    byte[] serialize(GameData domain) {
        FileContent fileContent = FileContent.builder()
            .gameData(domain)
            .processes(domain.getProcesses().stream().map(Process::toModel).toList())
            .build();

        return objectMapper.writeValueAsString(fileContent)
            .getBytes(StandardCharsets.UTF_8);
    }

    public GameData deserialize(Game game, byte[] entity) {
        FileContent fileContent = objectMapper.readValue(entity, FileContent.class);

        GameData gameData = fileContent.getGameData();
        List<Process> processes = fileContent.getProcesses()
            .stream()
            .flatMap(processModel -> {
                return processFactories.stream()
                    .filter(processFactory -> processFactory.getType() == processModel.getProcessType())
                    .map(processFactory -> processFactory.createFromModel(game, processModel));
            })
            .toList();

        gameData.getProcesses().addAll(processes);

        return gameData;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    private static class FileContent {
        private GameData gameData;
        private List<ProcessModel> processes;
    }
}
