package my.test.chatroombackend.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 8:42 PM
 */
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final StringRedisTemplate stringRedisTemplate;

    // TODO 看不明白 日后升级
    public Set<String> scanKeys(String pattern){

        Set<String> keys = stringRedisTemplate.execute(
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


}
