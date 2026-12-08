package com.echoofmemories.project.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

import com.echoofmemories.project.websocket.ChatWebSocketHandler;

/**
 * WebSocket配置类
 * 
 * @author EchoOfMemories
 * @since 2025-01-19
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册 WebSocket 处理器
        // 注意：由于 application.yml 中配置了 context-path: /api，
        // 这里只需要配置 /ws/chat，最终路径会变成 /api/ws/chat
        registry.addHandler(chatWebSocketHandler, "/ws/chat")
               .setAllowedOrigins("*"); // 允许所有来源访问，生产环境应限制
    }
    
    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxTextMessageBufferSize(8192); // 设置最大文本消息大小
        container.setMaxBinaryMessageBufferSize(8192); // 设置最大二进制消息大小
        container.setMaxSessionIdleTimeout(60000L); // 设置会话超时时间，毫秒
        return container;
    }
}
