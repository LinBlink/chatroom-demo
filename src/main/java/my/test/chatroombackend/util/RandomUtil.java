package my.test.chatroombackend.util;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/6/2026 9:57 下午
 */
@Component
 public class RandomUtil {

     public static final double DEFAULT_JITTERBOUND_PERCENTAGE  = 0.25;

    public static Duration randomTtl(Integer base, Integer jitterBound ){
        ThreadLocalRandom r = ThreadLocalRandom.current();
        int ttlInSecond = r.nextInt(base, jitterBound);
        return Duration.ofSeconds( ttlInSecond );
    }

    public static Duration randomTtl(Integer base){
        return randomTtl(base, (int) (base + base*DEFAULT_JITTERBOUND_PERCENTAGE));
    }
}
