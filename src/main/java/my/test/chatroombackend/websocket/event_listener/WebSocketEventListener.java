package my.test.chatroombackend.websocket.event_listener;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import my.test.chatroombackend.service.IUserService;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;

import java.security.Principal;
import java.time.Duration;
import java.util.Map;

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

    private final IUserService userService;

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

        // 用户已经完全失去连接，下面要删除该用户在所有房间的在线记录
        // 老是要根据用户名查id，redis要做缓存处理
        Long userid = userService.getIdByUsername(username);

        // 1 先查找到所有在线的房间
        String sessionId = event.getSessionId();
        String sessionKey = WS_SUBSCRIPTION + ":" + sessionId;

        Map<Object, Object> entries = redisTemplate.opsForHash()
                .entries(sessionKey);

        String key;

        // 再逐个减一
        for (Object roomId : entries.values()) {
            /*redisTemplate.opsForSet().remove(
                    ROOM_ONLINE_MEMBERS_KEY + ":" + roomId,
                    String.valueOf( userid )
            );*/
            key = ROOM_ONLINE_MEMBERS_KEY + ":" + roomId;
            Long remain = redisTemplate.opsForHash().increment(
                    key,
                    String.valueOf(userid),
                    -1
            );
            if (remain<=0) {
                redisTemplate.opsForHash().delete(
                    key,
                    String.valueOf(userid)
                );
            }

        }

        redisTemplate.delete( sessionKey );


    }

    @EventListener
    public void handleSubscribe(SessionSubscribeEvent event){

        // 包装消息以方便访问头信息等
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(
                event.getMessage()
        );
        String destination = accessor.getDestination();
        Principal user = event.getUser();

        // destination 判空
        if (destination == null) {
            return;
        }

        if (!destination.startsWith("/topic/chat")) {
            return;
        }

        String roomIdStr = destination.split("/topic/chat")[1].split("/")[1];

        if (StrUtil.isBlank(roomIdStr)) {
            return;
        }

        if (!StrUtil.isNumeric(roomIdStr)) {
            return;
        }

        long roomId = Long.parseLong(roomIdStr);

        if (user==null) {
            return;
        }

        Long userId = userService.getIdByUsername(user.getName());

        // userId 判空

        if (userId == null) {
            return;
        }

        // 有人订阅了该房间消息，则他在这个房间在线

        String key = ROOM_ONLINE_MEMBERS_KEY + ":" + roomId;

        // 不使用 set，使用 hash
        /*
        redisTemplate.opsForSet().add(
                key,
                String.valueOf( userId )
        );
        */
        redisTemplate.opsForHash().increment(
                key,
                String.valueOf( userId ),
                1
        );

        // 记录 subId 和 roomId 的对应关系
        // 根据 session 来维护

        String sessionId = accessor.getSessionId();
        String sessionKey = WS_SUBSCRIPTION + ":" + sessionId;

        String subscriptionId = accessor.getSubscriptionId();

        if (subscriptionId == null) {
            return;
        }

        redisTemplate.opsForHash().put(
                sessionKey,
                // 存对应关系,
                subscriptionId,
                String.valueOf(roomId)
        );

    }

    @EventListener
    public void handleUnSubscribe(SessionUnsubscribeEvent event){

        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(
                event.getMessage()
        );

        // 发现用户不再订阅该聊天室，移除该用户在聊天室的在线状态
        // 1 获取用户在哪个聊天室

        String sessionId = stompHeaderAccessor.getSessionId();
        String subscriptionId = stompHeaderAccessor.getSubscriptionId();

        if (subscriptionId == null) {
            return;
        }

        String sessionKey = WS_SUBSCRIPTION + ":" + sessionId;

        String roomId = (String) redisTemplate.opsForHash().get(
                sessionKey,
                subscriptionId
        );

        if (roomId == null) {
            return;
        }

        String onlineMembersKey = ROOM_ONLINE_MEMBERS_KEY + ":" + roomId;

        // 得到用户名
        Principal user = stompHeaderAccessor.getUser();

        if (user == null) {
            return;
        }

        String username = user.getName();

        if (StrUtil.isBlank(username)) {
            return;
        }

        Long userId = userService.getIdByUsername(username);

        if (userId == null) {
            return;
        }

        // 获取到在哪个聊天室之后，删除用户在该聊天室的在线状态
        /*
        redisTemplate.opsForSet()
                .remove(
                        onlineMembersKey,
                        String.valueOf(userId)
                );
        */
        Long remain = redisTemplate.opsForHash().increment(
                onlineMembersKey,
                String.valueOf(userId),
                -1
        );
        if (remain<=0) {
            redisTemplate.opsForHash().delete(
                    onlineMembersKey,
                    String.valueOf(userId)
            );
        }


        // 聊天状态删除后，删除session中的记录
        redisTemplate.opsForHash()
                .delete(
                        sessionKey,
                        subscriptionId
                );

    }

}
