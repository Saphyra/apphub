package com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted;

import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageListener;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.MESSAGE_LISTENER_ACCOUNT_DELETED;
import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.PLACEHOLDER_SERVICE;
import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.QUEUE_ACCOUNT_DELETED;

@Configuration
@Import(AccountDeletedRabbitMqDefinition.class)
@Profile("!test")
@Slf4j
public class AccountDeletedRabbitMqConsumerConfig {
    @Bean
    public SimpleMessageListenerContainer accountDeletedListenerContainer(
        ConnectionFactory connectionFactory,
        @Qualifier(MESSAGE_LISTENER_ACCOUNT_DELETED) MessageListener messageListener,
        @Value("${spring.application.name}") String serviceName
    ) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
        String queueName = QUEUE_ACCOUNT_DELETED.replace(PLACEHOLDER_SERVICE, serviceName);
        log.info("Creating listener container for queue {}", queueName);
        container.setQueueNames(queueName);
        container.setMessageListener(messageListener);
        container.setConcurrentConsumers(1);
        return container;
    }

    @Bean(MESSAGE_LISTENER_ACCOUNT_DELETED)
    AccountDeletedRabbitMqMessageListener accountDeletedRabbitMqMessageListener(ObjectMapper objectMapper, List<AccountDeletedProcessor> accountDeletedProcessors, UuidConverter uuidConverter) {
        return new AccountDeletedRabbitMqMessageListener(objectMapper, accountDeletedProcessors, uuidConverter);
    }
}
