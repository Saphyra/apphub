package com.github.saphyra.apphub.api.platform.monitoring.model;

public enum Feature {
    MEMORY_MONITORING,
    IN_MEMORY_DAO,
    MONITORING_METRICS,
    ELITE_BASE_MESSAGE_PROCESSING,
    ELITE_BASE_BUFFER_SYNCHRONIZATION,
    ELITE_BASE_QUERY,
    @Deprecated(since = "2026-10-03")
    ELITE_BASE_ORPHANED_RECORD_CLEANUP,
    DYNAMO_DB,
    ERROR_REPORT,
    CACHE,
    DB_TABLE_SIZE,
}
