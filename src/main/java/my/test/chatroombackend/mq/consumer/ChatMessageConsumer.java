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

import static my.test.chatroombackend.constants.RedisConstants.MESSAGE_EXISTS_KEY;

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
            messageService.save(message);

            // 能走到下面这一步表示save成功
            // 返回 true 表示设置成功，反之为 false
            Boolean setSuccess = redisTemplate.opsForValue()
                    .setIfAbsent(MESSAGE_EXISTS_KEY + ":" + message.getMessageId() , "EXIST");
            if (setSuccess == null || !setSuccess  ) {
                log.info("有相同消息到来");
            }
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
