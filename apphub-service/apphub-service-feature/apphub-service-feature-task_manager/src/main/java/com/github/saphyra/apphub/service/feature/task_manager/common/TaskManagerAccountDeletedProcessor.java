package com.github.saphyra.apphub.service.feature.task_manager.common;

import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import com.github.saphyra.apphub.service.feature.task_manager.domain.UserDeletionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class TaskManagerAccountDeletedProcessor implements AccountDeletedProcessor {
    private final UserDeletionService userDeletionService;

    @Override
    public void deleteAccount(UUID userId) {
        userDeletionService.delete(userId);
    }
}
