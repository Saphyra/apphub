package com.github.saphyra.apphub.lib.error_report;

import com.github.saphyra.apphub.lib.config.rabbitmq.message.error_report.ErrorReportRabbitMqPublisherConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@ComponentScan
@Import(ErrorReportRabbitMqPublisherConfig.class)
public class ErrorReporterAutoConfiguration {
}
