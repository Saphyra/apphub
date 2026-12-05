package com.github.saphyra.apphub.service.user.common;

import com.github.saphyra.apphub.api.etc.user.server.UserEventController;
import com.github.saphyra.apphub.service.user.ban.service.RevokeBanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
class UserEventControllerImpl implements UserEventController {
    private final RevokeBanService revokeBanService;
    private final AccountDeletionService accountDeletionService;

    @Override
    public void triggerAccountDeletion() {
        accountDeletionService.triggerAccountDeletion();
    }

    @Override
    public void triggerRevokeExpiredBans() {
        revokeBanService.revokeExpiredBans();
    }
}
