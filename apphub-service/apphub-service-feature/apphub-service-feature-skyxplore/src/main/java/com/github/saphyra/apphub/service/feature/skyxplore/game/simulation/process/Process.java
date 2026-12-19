package com.github.saphyra.apphub.service.feature.skyxplore.game.simulation.process;

import com.github.saphyra.apphub.service.feature.skyxplore.data.saved.ProcessDto;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessStatus;
import com.github.saphyra.apphub.service.feature.skyxplore.game.domain.data.ProcessType;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

public interface Process extends Comparable<Process> {
    ProcessType getType();

    UUID getProcessId();

    UUID getExternalReference();

    int getPriority();

    ProcessStatus getStatus();

    default void scheduleWork() {
        if (getStatus() == ProcessStatus.READY_TO_DELETE) {
            return;
        }

        try {
            LogHolder.log.info("");
            LogHolder.log.info("Working on {}", this);
            work();
            LogHolder.log.info("Finished working on {}", this);
            LogHolder.log.info("");
        } catch (Exception e) {
            throw new RuntimeException("Error occurred during processing of " + this, e);
        }
    }

    void work();

    void cleanup();

    ProcessDto toDto();

    default int compareTo(Process o) {
        return Integer.compare(o.getPriority(), getPriority());
    }

    boolean isExisting();

    void setExisting(boolean existing);

    @Slf4j
    final class LogHolder {
    }
}
