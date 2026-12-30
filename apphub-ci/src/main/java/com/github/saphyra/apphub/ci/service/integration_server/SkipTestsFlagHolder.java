package com.github.saphyra.apphub.ci.service.integration_server;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SkipTestsFlagHolder {
    @Getter
    private volatile boolean skipTests;

    public void setSkipTests(boolean st) {
        log.info("Setting skipTests to {}", st);
    }
}
