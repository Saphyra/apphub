package com.github.saphyra.apphub.service.feature.skyxplore.data.common;

import com.github.saphyra.apphub.lib.common_domain.DeleteByUserIdDao;
import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class SkyXploreDataAccountDeletedProcessor implements AccountDeletedProcessor {
    private final List<DeleteByUserIdDao> deleteByUserIdDaos;

    @Override
    @Transactional
    public void deleteAccount(UUID userId) {
        deleteByUserIdDaos.forEach(deleteByUserIdDao -> deleteByUserIdDao.deleteByUserId(userId));
    }
}
