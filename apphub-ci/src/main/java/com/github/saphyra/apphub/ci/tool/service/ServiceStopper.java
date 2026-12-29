package com.github.saphyra.apphub.ci.tool.service;

import com.github.saphyra.apphub.ci.tool.ProcessKiller;
import com.github.saphyra.apphub.ci.util.concurrent.ExecutorServiceBean;
import com.github.saphyra.apphub.ci.value.PlatformProperties;
import com.github.saphyra.apphub.ci.value.Service;
import com.github.saphyra.apphub.ci.value.Services;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ServiceStopper {
    private final ProcessKiller processKiller;
    private final PlatformProperties properties;
    private final Services services;
    private final ExecutorServiceBean executorServiceBean;

    public void stopLocalEnv(boolean stopDynamoDb) {
        if (stopDynamoDb) {
            processKiller.killByPort(properties.getLocalDynamoDbPort());
        }
        executorServiceBean.execute(services.getServices(), this::stopLocalService, 8)
            .forEach(er -> {
                if (!er.isSuccess()) {
                    log.error("Error during stopping service:", er.getException());
                }
            });

        log.info("Local server stopped.");
    }

    public void stopLocalService(Service service) {
        log.info("Stopping service {}", service.getName());

        processKiller.killByPort(service.getPort());

        log.info("Service {} stopped.", service.getName());
    }
}
