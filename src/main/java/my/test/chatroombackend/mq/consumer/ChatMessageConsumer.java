package my.test.chatroombackend.mq.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import my.test.chatroombackend.entity.po.Message;
import my.test.chatroombackend.mq.config.RabbitMQConfig;
import my.test.chatroombackend.service.IMessageService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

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

    @RabbitListener(
            queues = RabbitMQConfig.CHAT_QUEUE,
            containerFactory = "chatMessageContainerFactory"
    )
    public void handleMessage(Message message){
        // 完善幂等性
        log.info("正常处理消息");
        try {
            messageService.save(message);
        } catch (DuplicateKeyException e) {
            // 说明 数据存入成功了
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
