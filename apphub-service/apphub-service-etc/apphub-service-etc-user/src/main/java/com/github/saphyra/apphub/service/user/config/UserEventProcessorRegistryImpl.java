package com.github.saphyra.apphub.service.user.config;

import com.github.saphyra.apphub.api.etc.user.model.UserEndpoints;
import com.github.saphyra.apphub.api.platform.event_gateway.model.request.RegisterProcessorRequest;
import com.github.saphyra.apphub.lib.event.EmptyEvent;
import com.github.saphyra.apphub.lib.event.processor.EventProcessorRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class UserEventProcessorRegistryImpl implements EventProcessorRegistry {
    private final String host;

    public UserEventProcessorRegistryImpl(
        @Value("${event.serviceHost}") String host
    ) {
        this.host = host;
    }

    @Override
    public List<RegisterProcessorRequest> getRequests() {
        return Arrays.asList(
            RegisterProcessorRequest.builder()
                .host(host)
                .eventName(EmptyEvent.TRIGGER_ACCOUNT_DELETION)
                .url(UserEndpoints.EVENT_TRIGGER_ACCOUNT_DELETION)
                .build(),
            RegisterProcessorRequest.builder()
                .host(host)
                .eventName(EmptyEvent.TRIGGER_REVOKE_EXPIRED_BANS)
                .url(UserEndpoints.EVENT_TRIGGER_REVOKE_EXPIRED_BANS)
                .build()
        );
    }
}
