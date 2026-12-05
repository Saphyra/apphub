package com.github.saphyra.apphub.service.user.config.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@Data
public class UserProperties {
    @Value("${deleteAccountRepublishDelay}")
    private Duration deleteAccountRepublishDelay;
}
