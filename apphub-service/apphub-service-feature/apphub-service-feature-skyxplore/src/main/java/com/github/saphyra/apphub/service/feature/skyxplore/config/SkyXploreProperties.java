package com.github.saphyra.apphub.service.feature.skyxplore.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Configuration
@Validated
@Data
public class SkyXploreProperties {
    @Value("${abandonedGameExpirationSeconds}")
    @NotNull
    @Positive
    private Integer abandonedGameExpirationSeconds;

    @Value("${game.deletion.expirationMinutes}")
    private Integer gameDeletionExpirationMinutes;
}
