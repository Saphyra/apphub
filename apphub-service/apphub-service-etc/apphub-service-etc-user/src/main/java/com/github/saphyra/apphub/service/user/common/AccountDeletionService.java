package com.github.saphyra.apphub.service.user.common;

import com.github.saphyra.apphub.lib.common_domain.DeleteByUserIdDao;
import com.github.saphyra.apphub.lib.common_util.DateTimeUtil;
import com.github.saphyra.apphub.service.user.data.dao.user.MarkedForDeletionAt;
import com.github.saphyra.apphub.service.user.data.dao.user.UserDao;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.EXCHANGE_ACCOUNT_DELETED;
import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.MESSAGE_ACCOUNT_DELETED;

@Component
@RequiredArgsConstructor
@Slf4j
class AccountDeletionService {
    private static final ReadWriteLock LOCK = new ReentrantReadWriteLock(true);

    private final UserDao userDao;
    private final RabbitTemplate rabbitTemplate;
    private final DateTimeUtil dateTimeUtil;
    private final List<DeleteByUserIdDao> deleteByUserIdDaos;

    void triggerAccountDeletion() {
        LOCK.writeLock().lock();
        try {
            userDao.getUsersMarkedForDeletion()
                .forEach(this::deleteAccount);
        } finally {
            LOCK.writeLock().unlock();
        }
    }

    @Transactional
    void deleteAccount(UUID userId) {
        LOCK.readLock().lock();
        try {
            deleteByUserIdDaos.forEach(deleteByUserIdDao -> deleteByUserIdDao.deleteByUserId(userId));
        } finally {
            LOCK.readLock().unlock();
        }
    }

    private void deleteAccount(MarkedForDeletionAt markedForDeletionAt) {
        rabbitTemplate.convertAndSend(EXCHANGE_ACCOUNT_DELETED, MESSAGE_ACCOUNT_DELETED, markedForDeletionAt.userId());

        userDao.updateMarkedForDeletion(new MarkedForDeletionAt(markedForDeletionAt.userId(), markedForDeletionAt.markedForDeletionAt(), dateTimeUtil.getCurrentTimeEpochSeconds()));
    }
}
