package my.test.chatroombackend.mq.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import my.test.chatroombackend.entity.po.Message;
import my.test.chatroombackend.mq.config.RabbitMQConfig;
import my.test.chatroombackend.service.IMessageService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

import static my.test.chatroombackend.constants.RedisConstants.*;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 11:28 PM
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ChatMessageConsumer {

    private final IMessageService messageService;
    private final StringRedisTemplate redisTemplate;

    @RabbitListener(
            queues = RabbitMQConfig.CHAT_QUEUE,
            containerFactory = "chatMessageContainerFactory"
    )
    public void handleMessage(Message message){
        // 完善幂等性
        log.info("正常处理消息");
        try {

            // 先检查 SETNX 有没有值，如果有了，就说明入库成功，直接返回
            String setValue = redisTemplate.opsForValue().get(MESSAGE_EXISTS_KEY + ":" + message.getMessageId());

            if("EXIST".equals(setValue)){
                return;
            }


            messageService.save(message);

            // 如果没有值，就执行 SETNX
            // 能走到下面这一步表示save成功
            // 返回 true 表示设置成功，反之为 false
            redisTemplate.opsForValue()
                    .setIfAbsent(
                            MESSAGE_EXISTS_KEY + ":" + message.getMessageId() ,
                            "EXIST",
                            Duration.ofSeconds(
                                    MESSAGE_TTL_S
                                    // 这个值要怎么取？我不会
                            )
                    );

        } catch (DuplicateKeyException e) {
            log.info("有相同消息到来，消息重复");
        }
    }


    @RabbitListener(
            queues = RabbitMQConfig.CHAT_DLQ_QUEUE
    )
    public void handleFailedMessage(Message message){
        log.error("Chat死信队列收到消息");
    }

}
