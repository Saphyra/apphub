package com.github.saphrya.apphub.service.platform.authorization.controller;

import com.github.saphrya.apphub.service.platform.authorization.service.LogoutService;
import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class AuthorizationAccountDeletedProcessor implements AccountDeletedProcessor {
    private final LogoutService logoutService;

    @Override
    public void deleteAccount(UUID userId) {
        try {
            logoutService.invalidateAllRefreshTokens(userId);
        } catch (ResourceAccessException e) {
            log.warn("Failed to invalidate refresh tokens for user {}. Reason: {}", userId, e.getMessage());
        }

    }
}
