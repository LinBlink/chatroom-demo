package my.test.chatroombackend.redis;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/6/2026 7:24 下午
 */

@SpringBootTest
@Slf4j
public class TestRedis {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DefaultRedisScript<Long> trafficLimitScript;

    int threshold = 10;

    @Test
    void testTrafficLimit(){
        String key = "rate:test:fixed";

        redisTemplate.delete(key);

        for (int i = 1; i < 20; i++) {

            Long executeRst = redisTemplate.execute(
                    trafficLimitScript,
                    List.of(key),
                    String.valueOf(threshold),
                    "2"
            );

             log.info("第{}次调用，返回{}", i, executeRst);

             /*
            if (i<=threshold) {
                assertEquals(1L, executeRst, "前 " + threshold + " 次应该放行" );
            }else{
                assertEquals(0L, executeRst, "超过阈值应该拒绝");
            }
            */

        }


    }

}
