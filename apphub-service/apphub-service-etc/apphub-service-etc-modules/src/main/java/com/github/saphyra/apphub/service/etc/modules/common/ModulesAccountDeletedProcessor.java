package com.github.saphyra.apphub.service.etc.modules.common;

import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import com.github.saphyra.apphub.service.etc.modules.dao.favorite.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class ModulesAccountDeletedProcessor implements AccountDeletedProcessor {
    private final FavoriteService favoriteService;

    @Override
    public void deleteAccount(UUID userId) {
        favoriteService.deleteByUserId(userId);
    }
}
