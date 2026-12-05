package com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.*;

@Configuration
@Profile("!test")
@Slf4j
class AccountDeletedRabbitMqDefinition {
    @Bean
    TopicExchange accountDeletedExchange() {
        log.info("Creating exchange {}", EXCHANGE_ACCOUNT_DELETED);
        return new TopicExchange(EXCHANGE_ACCOUNT_DELETED, true, false);
    }

    @Bean
    Queue accountDeletedQueue(@Value("${spring.application.name}") String serviceName) {
        String queue = QUEUE_ACCOUNT_DELETED.replace(PLACEHOLDER_SERVICE, serviceName);
        log.info("Creating queue {}", queue);
        return QueueBuilder.durable(queue)
                .build();
    }

    @Bean
    Binding accountDeletedBinding(Queue accountDeletedQueue, TopicExchange accountDeletedExchange) {
        log.info("Creating binding for queue {} and exchange {}", accountDeletedQueue.getName(), accountDeletedExchange.getName());
        return BindingBuilder.bind(accountDeletedQueue)
                .to(accountDeletedExchange)
                .with(MESSAGE_ACCOUNT_DELETED);
    }
}
