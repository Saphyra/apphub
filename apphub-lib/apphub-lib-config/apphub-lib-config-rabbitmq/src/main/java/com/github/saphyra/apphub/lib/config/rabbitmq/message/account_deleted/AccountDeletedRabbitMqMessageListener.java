package com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted;

import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
public class AccountDeletedRabbitMqMessageListener implements MessageListener {
    private final ObjectMapper objectMapper;
    private final List<AccountDeletedProcessor> accountDeletedProcessors;
    private final UuidConverter uuidConverter;

    @Override
    public void onMessage(Message message) {
        UUID userId = uuidConverter.convertEntity(objectMapper.readValue(message.getBody(), String.class));
        log.info("Processing account deleted message for userId: {}", userId);

        accountDeletedProcessors.forEach(processor -> processor.deleteAccount(userId));
    }
}
