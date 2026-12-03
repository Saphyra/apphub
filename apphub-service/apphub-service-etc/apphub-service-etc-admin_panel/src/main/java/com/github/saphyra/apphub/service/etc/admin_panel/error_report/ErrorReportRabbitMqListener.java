package com.github.saphyra.apphub.service.etc.admin_panel.error_report;

import com.github.saphyra.apphub.api.etc.admin_panel.model.model.error_report.ErrorReport;
import com.github.saphyra.apphub.service.etc.admin_panel.error_report.service.report.ReportErrorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import static com.github.saphyra.apphub.lib.config.rabbitmq.RabbitMqConstants.MESSAGE_LISTENER_ERROR_REPORT;

@Component(MESSAGE_LISTENER_ERROR_REPORT)
@RequiredArgsConstructor
@Slf4j
class ErrorReportRabbitMqListener implements MessageListener {
    private final ReportErrorService reportErrorService;
    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message) {
        ErrorReport errorReport = objectMapper.readValue(message.getBody(), ErrorReport.class);
        log.info("Received error report from service {}", errorReport.getService());
        reportErrorService.saveReport(errorReport);
    }
}
