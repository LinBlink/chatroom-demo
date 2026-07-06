package my.test.chatroombackend.websocket.controller;

import cn.hutool.core.util.StrUtil;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.dto.ChatMessageDTO;
import my.test.chatroombackend.entity.po.Message;
import my.test.chatroombackend.mq.config.RabbitMQConfig;
import my.test.chatroombackend.service.IRoomMemberService;
import my.test.chatroombackend.service.IUserService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Duration;
import java.util.UUID;

import static my.test.chatroombackend.constants.RedisConstants.ONLINE_HEARTBEAT_KEY;
import static my.test.chatroombackend.constants.RedisConstants.ONLINE_HEARTBEAT_TTL_SECOND;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 12:07 AM
 */
@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    private final IUserService userService;

    private final StringRedisTemplate redisTemplate;

    private final RabbitTemplate rabbitTemplate;

    private final IRoomMemberService roomMemberService;


    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessageDTO message, Principal principal) {

        // 收到消息，得到消息发送者

        String username = principal.getName();

        message.setSender(
                username
        );

        // 将消息广播出去

        // 播之前进行权限校验

        // TODO Redis 防洪？
        Boolean joined = roomMemberService.checkIfRoomJoined(
                userService.getIdByUsername(message.getSender()),
                message.getRoomId()
        );

        if (!joined) {
            // TODO 如何反馈给发送者无权进入聊天室？
            throw new RuntimeException("用户非该聊天室成员，无权进入该聊天室");
        }

        messagingTemplate.convertAndSend(
                "/topic/chat/" + message.getRoomId(),
                message);

        // 将消息入库，使用 RabbitMQ 消息队列

        Long userId = userService.getIdByUsername(username);
        Message msg2db = new Message();
        msg2db.setSenderId(userId);
        msg2db.setContent(message.getContent());
        msg2db.setMessageId( UUID.randomUUID().toString() );
        msg2db.setRoomId(message.getRoomId());

        // 发送消息
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.CHAT_EXCHANGE,
                RabbitMQConfig.CHAT_ROUTING_KEY,
                msg2db
        );


    }

    @MessageMapping("/heartbeat")
    public void handleHeartbeat( Principal principal ){
        String username = principal.getName();
        if( username == null || StrUtil.isBlank(username)){
            return;
        }
        redisTemplate.opsForValue()
                .set(
                        ONLINE_HEARTBEAT_KEY + ":" + username,
                        "1",
                        Duration.ofSeconds(ONLINE_HEARTBEAT_TTL_SECOND)
                );
    }



}

