package com.github.saphyra.apphub.lib.config.rabbitmq.message.error_report;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.EXCHANGE_ERROR_REPORT;
import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.MESSAGE_ERROR_REPORT;
import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.QUEUE_ERROR_REPORT;

@Configuration
@Profile("!test")
@Slf4j
class ErrorReportRabbitMqDefinition {
    @Bean
    TopicExchange errorReportExchange() {
        log.info("Creating exchange {}", EXCHANGE_ERROR_REPORT);
        return new TopicExchange(EXCHANGE_ERROR_REPORT, true, false);
    }

    @Bean
    Queue errorReportQueue() {
        String queue = QUEUE_ERROR_REPORT;
        log.info("Creating queue {}", queue);
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    Binding errorReportBinding(Queue errorReportQueue, TopicExchange errorReportExchange) {
        log.info("Creating binding for queue {} and exchange {}", errorReportQueue.getName(), errorReportExchange.getName());
        return BindingBuilder.bind(errorReportQueue).to(errorReportExchange)
            .with(MESSAGE_ERROR_REPORT);
    }
}

