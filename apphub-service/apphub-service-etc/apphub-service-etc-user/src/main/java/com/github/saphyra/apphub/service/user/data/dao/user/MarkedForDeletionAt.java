package com.github.saphyra.apphub.service.user.data.dao.user;

import java.util.UUID;

public record MarkedForDeletionAt(UUID userId, Long markedForDeletionAt, Long publishedAt) {
}
