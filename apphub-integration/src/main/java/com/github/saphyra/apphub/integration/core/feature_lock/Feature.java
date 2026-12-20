package com.github.saphyra.apphub.integration.core.feature_lock;

import lombok.Getter;

public enum Feature {
    ROLE_TEST,
    MIGRATION_TASK,
    ELITE_BASE_QUERY,
    ;

    @Getter
    private final int permits;

    Feature() {
        this.permits = 1;
    }

    Feature(int permits) {
        this.permits = permits;
    }
}
