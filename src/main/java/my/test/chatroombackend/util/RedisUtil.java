package my.test.chatroombackend.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 8:42 PM
 */
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final StringRedisTemplate redisTemplate;


    private static final Duration DEFAULT_LOCK_TTL = Duration.ofSeconds(60);

    // TODO 看不明白 日后升级
    public Set<String> scanKeys(String pattern){

        Set<String> keys = redisTemplate.execute(
                (RedisCallback<Set<String>>) connection ->
               {
                   Set<String> result = new HashSet<>();
                   Cursor<byte[]> cursor = connection.scan(
                           ScanOptions.scanOptions()
                                   .match(pattern)
                                   .count(1000)
                                   .build()
                   );
                   while (cursor.hasNext()) {
                       result.add(
                               new String(cursor.next())
                       );
                   }
                   return result;
               }
        );

        return keys;
    }

    public String tryLock(String key){

        String lockToken = UUID.randomUUID().toString();

        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(
                        key,
                        lockToken,
                        DEFAULT_LOCK_TTL);

        if (locked==null) {
            return null;
        }

        return locked ? lockToken : null;

    }

    private final DefaultRedisScript<Long> unlockScript;

    public Boolean unlock(String key, String token){

        /*
        * script 内容：
            -- key: redis的key | argv: 传入的key对应的value

            --    如果key中的uuid和传入的uuid相等，删除uuid
            if redis.call('get',KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            else
                -- 失败返回0
                return 0
            end
            -- 注意返回的是整数
        * */

        Long executeRst = redisTemplate.execute(
                unlockScript, // 传什么脚本
                List.of(key),
                token
        );

        if (executeRst>0) {
            return true;
        }

        return false;

    }


}
