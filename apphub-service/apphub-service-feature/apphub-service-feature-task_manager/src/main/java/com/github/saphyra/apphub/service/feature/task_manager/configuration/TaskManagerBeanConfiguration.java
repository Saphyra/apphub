package com.github.saphyra.apphub.service.feature.task_manager.configuration;

import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedRabbitMqConsumerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import(AccountDeletedRabbitMqConsumerConfig.class)
class TaskManagerBeanConfiguration {
    @Bean
    IdGenerator idGenerator() {
        return new IdGenerator();
    }
}
