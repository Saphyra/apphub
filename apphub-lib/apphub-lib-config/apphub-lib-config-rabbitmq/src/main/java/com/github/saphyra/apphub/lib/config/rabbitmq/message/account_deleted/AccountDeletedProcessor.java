package com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted;

import java.util.UUID;

public interface AccountDeletedProcessor {
    void deleteAccount(UUID userId);
}
