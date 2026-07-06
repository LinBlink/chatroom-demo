package my.test.chatroombackend.websocket.config;

import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.websocket.handshake_handler.CustomHandshakeHandler;
import my.test.chatroombackend.websocket.interceptor.JwtHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/3/2026 11:54 PM
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;

    private final CustomHandshakeHandler customHandshakeHandler;

    // STOMP 协议

    /**
     * 接收来自哪里的URL
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(
                        "/ws"
                )
                .addInterceptors(jwtHandshakeInterceptor)
                .setHandshakeHandler(customHandshakeHandler)
                .withSockJS();
    }

    /**
     * 消息往哪里发送
     *
     * @param registry
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        registry.setApplicationDestinationPrefixes("/app");

        registry.enableSimpleBroker(
                "/topic",
                "/queue"
        ); // 客户端从哪里拿广播消息
    }
}
