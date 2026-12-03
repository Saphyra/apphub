package com.github.saphyra.apphub.service.user.common;

import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserAccountDeletedProcessor implements AccountDeletedProcessor {
    private final AccountDeletionService accountDeletionService;

    @Override
    public void deleteAccount(UUID userId) {
        accountDeletionService.deleteAccount(userId);
    }
}
