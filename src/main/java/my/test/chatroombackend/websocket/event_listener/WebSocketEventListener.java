package my.test.chatroombackend.websocket.event_listener;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.time.Duration;

import static my.test.chatroombackend.constants.RedisConstants.*;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 5:02 PM
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final StringRedisTemplate redisTemplate;


    @EventListener
    public void handleConnect(SessionConnectEvent event) {

        Principal user = event.getUser();
        if(  user == null ){
            log.warn("用户连接到聊天室时无法取得 Principal");
            return;
        }
        String username = user.getName();
        if(  username == null || StrUtil.isBlank(username)){
            log.warn("用户连接到聊天室时无法取得 username");
            return;
        }

        // redis

        Long onlineCount = redisTemplate.opsForHash()
                .increment(ONLINE_USERS_COUNT_KEY,
                        username, 1);

        if (onlineCount < 1) {
            redisTemplate.opsForHash().put(
                    ONLINE_USERS_COUNT_KEY,
                    username, 1L
            );
        }

        redisTemplate.opsForValue()
                .set(
                        ONLINE_HEARTBEAT_KEY + ":" + username,
                        "1",
                        Duration.ofSeconds(ONLINE_HEARTBEAT_TTL_SECOND)
                );

    }


    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event){

        Principal user = event.getUser();
        if(  user == null ){
            log.warn("用户连接到聊天室时无法取得 Principal");
            return;
        }
        String username = user.getName();
        if(  username == null || StrUtil.isBlank(username)){
            log.warn("用户连接到聊天室时无法取得 username");
            return;
        }

        Long onlineCount = redisTemplate.opsForHash()
                .increment(ONLINE_USERS_COUNT_KEY,
                        username, -1);
        // 删除检查
        if (onlineCount <= 0) {
            redisTemplate.opsForHash().delete(
                    ONLINE_USERS_COUNT_KEY,
                    username
            );
        }

        // 清除 heartbeat 检测
        redisTemplate.opsForValue()
                .getAndDelete(
                        ONLINE_HEARTBEAT_KEY + ":" + username
                );

    }

}
