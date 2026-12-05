package com.github.saphyra.apphub.service.notebook.common;

import com.github.saphyra.apphub.lib.common_domain.AccessToken;
import com.github.saphyra.apphub.lib.common_domain.DeleteByUserIdDao;
import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import com.github.saphyra.apphub.lib.security.access_token.AccessTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class NotebookAccountDeletedProcessor implements AccountDeletedProcessor {
    private final List<DeleteByUserIdDao> daos;
    private final AccessTokenProvider accessTokenProvider;

    @Override
    @SneakyThrows
    public void deleteAccount(UUID userId) {
        try (AutoCloseable _ = accessTokenProvider.set(AccessToken.builder().userId(userId).build())) {
            daos.forEach(deleteByUserIdDao -> deleteByUserIdDao.deleteByUserId(userId));
        }
    }
}
