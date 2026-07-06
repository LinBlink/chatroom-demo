package my.test.chatroombackend.mq.config;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.interceptor.RetryOperationsInterceptor;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/5/2026 10:24 AM
 */
@Configuration
@RequiredArgsConstructor
public class MultiRetryConfig {


    // ================= jackson2JsonMessageConverter =================

    private final MessageConverter jackson2JsonMessageConverter;


    @Bean
    public RetryOperationsInterceptor retryOperationsInterceptorChatMessage(){
        return RetryInterceptorBuilder.stateless()
                .maxAttempts(5)
                .backOffOptions(1000,2.0,10000) // 退避策略
                .recoverer(
                        new RejectAndDontRequeueRecoverer()
                ) // 耗尽后拒绝，进入死信
                .build();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory chatMessageContainerFactory(
            ConnectionFactory connectionFactory
    ){
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();

        factory.setConnectionFactory( connectionFactory );
        factory.setAdviceChain( retryOperationsInterceptorChatMessage() );
        factory.setMessageConverter( jackson2JsonMessageConverter );

        return factory;
    }

}
