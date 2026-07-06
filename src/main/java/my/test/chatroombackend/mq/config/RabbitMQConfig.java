package my.test.chatroombackend.mq.config;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 11:16 PM
 */
@Configuration
@RequiredArgsConstructor
public class RabbitMQConfig {

    // chat message 消费队列
    public static final String CHAT_QUEUE = "chat.message.queue";

    // chat message 交换机
    public static final String CHAT_EXCHANGE = "chat.message.exchange";

    public static final String CHAT_ROUTING_KEY = "chat.message";

    // ================= DLX =================

    public static final String CHAT_DLX_EXCHANGE = "chat.message.dlx.exchange";

    public static final String CHAT_DLQ_QUEUE = "chat.message.dlq.queue";

    public static final String CHAT_DLQ_ROUTING_KEY = "chat.message.dlq";


    @Bean
    public Queue chatMessageQueue(){
        return QueueBuilder.durable( CHAT_QUEUE )
                .withArgument("x-dead-letter-exchange", CHAT_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key",
                        CHAT_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public DirectExchange chatMessageExchange(){
        return new DirectExchange(CHAT_EXCHANGE);
    }

    @Bean
    public Binding chatMessageBinding(){
        return BindingBuilder.bind( chatMessageQueue() )
                .to( chatMessageExchange() )
                .with( CHAT_ROUTING_KEY );
    }


    // ================= DLX =================

    @Bean
    public DirectExchange chatDlxExchange(){
        return new DirectExchange(CHAT_DLX_EXCHANGE);
    }

    @Bean
    public Queue chatDlqQueue(){
        return new Queue(CHAT_DLQ_QUEUE, true);
    }

    @Bean
    public Binding chatDlqBinding(){
        return BindingBuilder
                .bind( chatDlqQueue() )
                .to(chatDlxExchange())
                .with( CHAT_DLQ_ROUTING_KEY );
    }

    // ================= converter =================
    /**
     * 配置  jackson2Json
     * SpringBoot 会自动检测到这个 Bean 并且使用
     * @return
     */
    @Bean
    public MessageConverter jackson2JsonMessageConverter(){
        return new Jackson2JsonMessageConverter();
    }



}
