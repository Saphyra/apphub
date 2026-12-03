package com.github.saphyra.apphub.api.etc.user.server;

import com.github.saphyra.apphub.api.etc.user.model.UserEndpoints;
import org.springframework.web.bind.annotation.PostMapping;

public interface UserEventController {
    /**
     * Delete users marked for deletion, and if they can be deleted, triggers the user removal by firing a DeleteAccountEvent
     * Triggered by scheduler-service
     */
    @PostMapping(UserEndpoints.EVENT_TRIGGER_ACCOUNT_DELETION)
    void triggerAccountDeletion();

    /**
     * Removing the bans, when they are expired.
     * Triggered by scheduler-service
     */
    @PostMapping(UserEndpoints.EVENT_TRIGGER_REVOKE_EXPIRED_BANS)
    void triggerRevokeExpiredBans();
}
