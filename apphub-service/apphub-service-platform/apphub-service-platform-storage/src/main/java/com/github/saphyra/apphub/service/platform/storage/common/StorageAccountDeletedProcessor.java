package com.github.saphyra.apphub.service.platform.storage.common;

import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedProcessor;
import com.github.saphyra.apphub.lib.security.access_token.AccessTokenProvider;
import com.github.saphyra.apphub.service.platform.storage.dao.stored_file.StoredFileDao;
import com.github.saphyra.apphub.service.platform.storage.service.DeleteFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class StorageAccountDeletedProcessor implements AccountDeletedProcessor {
    private final StoredFileDao storedFileDao;
    private final DeleteFileService deleteFileService;
    private final AccessTokenProvider accessTokenProvider;

    @Override
    public void deleteAccount(UUID userId) {
        try (var _ = accessTokenProvider.set(userId)) {
            storedFileDao.getByUserId(userId)
                .forEach(storedFile -> deleteFileService.deleteFile(userId, storedFile));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
