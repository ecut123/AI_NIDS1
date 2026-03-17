package com.example.nids.config;

import com.example.nids.alert.ws.AlertWebSocketHandler;
import com.example.nids.detect.ws.RealtimeDetectWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AlertWebSocketHandler alertWebSocketHandler;
    private final RealtimeDetectWebSocketHandler realtimeDetectWebSocketHandler;

    public WebSocketConfig(
            AlertWebSocketHandler alertWebSocketHandler,
            RealtimeDetectWebSocketHandler realtimeDetectWebSocketHandler
    ) {
        this.alertWebSocketHandler = alertWebSocketHandler;
        this.realtimeDetectWebSocketHandler = realtimeDetectWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(alertWebSocketHandler, "/ws/alerts")
                .setAllowedOriginPatterns("*");
        registry.addHandler(realtimeDetectWebSocketHandler, "/ws/realtime-detect")
                .setAllowedOriginPatterns("*");
    }
}
