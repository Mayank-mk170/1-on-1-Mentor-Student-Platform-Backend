package com.mentorplatform.config;

import com.mentorplatform.security.WebSocketAuthChannelInterceptor;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final WebSocketAuthChannelInterceptor authInterceptor;

    public WebSocketConfig(
            WebSocketAuthChannelInterceptor authInterceptor
    ) {
        this.authInterceptor = authInterceptor;
    }

    // ==========================================
    // MESSAGE BROKER
    // ==========================================

    @Override
    public void configureMessageBroker(
            MessageBrokerRegistry registry
    ) {

        // Clients subscribe to destinations starting with /topic
        registry.enableSimpleBroker("/topic");

        // Clients send messages to destinations starting with /app
        registry.setApplicationDestinationPrefixes("/app");
    }

    // ==========================================
    // WEBSOCKET ENDPOINT
    // ==========================================

    @Override
    public void registerStompEndpoints(
            StompEndpointRegistry registry
    ) {

        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns(
                        "http://localhost:5173",
                        "http://localhost:5174",
                        "https://1-on-1-mentor-student-platform-fron-ten.vercel.app"
                );
    }

    // ==========================================
    // WEBSOCKET AUTHENTICATION
    // ==========================================

    @Override
    public void configureClientInboundChannel(
            ChannelRegistration registration
    ) {
        registration.interceptors(authInterceptor);
    }
}
