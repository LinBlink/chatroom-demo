package my.test.chatroombackend.websocket.handshake_handler;

import my.test.chatroombackend.websocket.principal.StompPrincipal;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 2:08 PM
 */
@Component
public class CustomHandshakeHandler extends DefaultHandshakeHandler {

    // Handshake 时将HTTP的字段存入 WebSocket 专用 Principal

    @Nullable
    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {

        String username = (String) attributes.get("username");
        return new StompPrincipal(username);

    }
}
