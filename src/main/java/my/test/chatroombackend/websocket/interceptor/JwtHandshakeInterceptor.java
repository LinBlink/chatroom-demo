package my.test.chatroombackend.websocket.interceptor;

import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.util.JwtUtil;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 1:20 PM
 */
@Component
@RequiredArgsConstructor
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        // ws://domain/ws?token=xxx&...
        // String query = request.getURI().getQuery();
        // String token = query.split("token=")[1].split("&")[0];
        String token = UriComponentsBuilder.fromUri(request.getURI())
                .build()
                .getQueryParams()
                .getFirst("token");

        if (token == null) {
            return false;
        }

        Boolean validated = null;
        try {
            validated = jwtUtil.validateToken(token);
            if (!jwtUtil.extractType(token).equals("access")) {
                return false;
            }
        } catch (Exception e) {
            return false;
        }

        if (validated) {
            attributes.put("username", jwtUtil.extractUsername(token));
            return true;
        }

        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, @Nullable Exception exception) {

    }
}
