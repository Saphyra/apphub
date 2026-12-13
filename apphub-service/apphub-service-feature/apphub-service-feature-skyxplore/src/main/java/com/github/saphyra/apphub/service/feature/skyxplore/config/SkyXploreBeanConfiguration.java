package com.github.saphyra.apphub.service.feature.skyxplore.config;

import com.github.saphyra.apphub.api.feature.skyxplore.request.game_creation.SkyXploreGameCreationRequest;
import com.github.saphyra.apphub.lib.common_domain.BiWrapper;
import com.github.saphyra.apphub.lib.common_util.ApplicationContextProxy;
import com.github.saphyra.apphub.lib.common_util.DateTimeConverter;
import com.github.saphyra.apphub.lib.common_util.IdGenerator;
import com.github.saphyra.apphub.lib.common_util.Random;
import com.github.saphyra.apphub.lib.common_util.RomanNumberConverter;
import com.github.saphyra.apphub.lib.common_util.SleepService;
import com.github.saphyra.apphub.lib.common_util.converter.UuidConverter;
import com.github.saphyra.apphub.lib.config.common.FilterOrder;
import com.github.saphyra.apphub.lib.config.rabbitmq.message.account_deleted.AccountDeletedRabbitMqConsumerConfig;
import com.github.saphyra.apphub.lib.data.loader.ContentLoaderFactory;
import com.github.saphyra.apphub.lib.geometry.CrossCalculator;
import com.github.saphyra.apphub.lib.geometry.DistanceCalculator;
import com.github.saphyra.apphub.lib.geometry.RandomCoordinateProvider;
import com.github.saphyra.apphub.service.feature.skyxplore.game.common.properties.GameProperties;
import com.github.saphyra.apphub.service.feature.skyxplore.lobby.controller.filter.LobbyLastAccessInterceptorFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Configuration
@Import(AccountDeletedRabbitMqConsumerConfig.class)
public class SkyXploreBeanConfiguration {
    @Bean
    DateTimeConverter dateTimeConverter() {
        return new DateTimeConverter();
    }

    @Bean
    Random random() {
        return new Random();
    }

    @Bean
    RomanNumberConverter romanNumberConverter() {
        return new RomanNumberConverter();
    }

    @Bean
    ContentLoaderFactory contentLoaderFactory(ObjectMapper objectMapper, PathMatchingResourcePatternResolver pathMatchingResourcePatternResolver) {
        return new ContentLoaderFactory(objectMapper, pathMatchingResourcePatternResolver);
    }

    @Bean
    PathMatchingResourcePatternResolver pathMatchingResourcePatternResolver() {
        return new PathMatchingResourcePatternResolver();
    }

    @Bean
    FilterRegistrationBean<LobbyLastAccessInterceptorFilter> metricsFilterFilterRegistrationBean(LobbyLastAccessInterceptorFilter filter) {
        FilterRegistrationBean<LobbyLastAccessInterceptorFilter> filterRegistrationBean = new FilterRegistrationBean<>();
        filterRegistrationBean.setFilter(filter);
        filterRegistrationBean.setOrder(FilterOrder.ACCESS_TOKEN_FILTER.getFilterOrder() + 1);
        filterRegistrationBean.addUrlPatterns("/api/**");
        return filterRegistrationBean;
    }

    @Bean
    IdGenerator idGenerator() {
        return new IdGenerator();
    }

    @Bean
    UuidConverter uuidConverter() {
        return new UuidConverter();
    }

    @Bean
    DistanceCalculator distanceCalculator() {
        return new DistanceCalculator();
    }

    @Bean
    CrossCalculator crossCalculator(DistanceCalculator distanceCalculator) {
        return new CrossCalculator(distanceCalculator);
    }

    @Bean
    @ConditionalOnMissingBean(SleepService.class)
    SleepService sleepService() {
        return new SleepService();
    }

    @Bean
    BlockingQueue<BiWrapper<SkyXploreGameCreationRequest, UUID>> gameCreationQueue(GameProperties gameProperties) {
        return new ArrayBlockingQueue<>(gameProperties.getCreationQueueSize());
    }

    @Bean
    RandomCoordinateProvider randomCoordinateProvider(Random random) {
        return new RandomCoordinateProvider(random);
    }

    @Bean
    ApplicationContextProxy applicationContextProxy(ConfigurableApplicationContext applicationContext) {
        return new ApplicationContextProxy(applicationContext);
    }
}
