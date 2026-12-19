package com.github.saphyra.apphub.service.user.common;

import com.github.saphyra.apphub.service.user.ban.service.RevokeBanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
class UserScheduler {
    private final RevokeBanService revokeBanService;
    private final AccountDeletionService accountDeletionService;

    @Scheduled(fixedRateString = "${user.interval.deletion}")
    public void triggerAccountDeletion() {
        accountDeletionService.triggerAccountDeletion();
    }

    @Scheduled(fixedRateString = "${user.interval.revokeBan}")
    public void triggerRevokeExpiredBans() {
        revokeBanService.revokeExpiredBans();
    }
}
