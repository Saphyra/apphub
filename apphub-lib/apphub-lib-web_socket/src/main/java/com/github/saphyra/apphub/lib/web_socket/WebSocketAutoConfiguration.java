package com.github.saphyra.apphub.lib.web_socket;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.socket.config.annotation.EnableWebSocket;

@AutoConfiguration
@EnableWebSocket
@ComponentScan
@EnableScheduling
public class WebSocketAutoConfiguration {
}
