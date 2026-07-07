package my.test.chatroombackend.config.redis;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/7/2026 12:11 PM
 */
@Configuration
public class RedisScriptConfig {

    @Bean
    public DefaultRedisScript<Long> unlockScript(){
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();

        redisScript.setLocation(
                new ClassPathResource(
                        "lua/unlock.lua"
                )
        );

        redisScript.setResultType(Long.class);

        return redisScript;

    }

    @Bean
    public DefaultRedisScript<Long> trafficLimitScript(){
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();

        redisScript.setLocation(
                new ClassPathResource(
                        "lua/traffic_limit.lua"
                )
        );

        redisScript.setResultType(Long.class);

        return redisScript;

    }

}
