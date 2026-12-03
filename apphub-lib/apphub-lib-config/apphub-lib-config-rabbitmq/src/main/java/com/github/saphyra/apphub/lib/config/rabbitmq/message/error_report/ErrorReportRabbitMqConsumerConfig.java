package com.github.saphyra.apphub.lib.config.rabbitmq.message.error_report;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageListener;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.MESSAGE_LISTENER_ERROR_REPORT;
import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.QUEUE_ERROR_REPORT;

@Configuration
@Import(ErrorReportRabbitMqDefinition.class)
@Profile("!test")
@Slf4j
public class ErrorReportRabbitMqConsumerConfig {
    @Bean
    public SimpleMessageListenerContainer errorReportListenerContainer(
        ConnectionFactory connectionFactory,
        @Qualifier(MESSAGE_LISTENER_ERROR_REPORT) MessageListener messageListener
    ) {
        SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
        String queueName = QUEUE_ERROR_REPORT;
        log.info("Creating listener container for queue {}", queueName);
        container.setQueueNames(queueName);
        container.setMessageListener(messageListener);
        container.setConcurrentConsumers(1);
        return container;
    }
}

