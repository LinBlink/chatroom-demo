package my.test.chatroombackend.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.dto.UserLoginDTO;
import my.test.chatroombackend.entity.dto.UserRegisterDTO;
import my.test.chatroombackend.entity.po.User;
import my.test.chatroombackend.entity.vo.OnlineStatusVO;
import my.test.chatroombackend.exception.UserBusinessException;
import my.test.chatroombackend.mapper.UserMapper;
import my.test.chatroombackend.service.IUserService;
import my.test.chatroombackend.util.RandomUtil;
import my.test.chatroombackend.util.RedisUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static my.test.chatroombackend.constants.RedisConstants.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-03
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    private final StringRedisTemplate redisTemplate;


    private final RedisUtil redisUtil;


    @Override
    public void saveUser(UserRegisterDTO userRegisterDTO) {

        Long usernameCount = lambdaQuery().eq(
                User::getUsername,
                userRegisterDTO.getUsername()
        ).count();

        if (usernameCount>0) {
            throw new UserBusinessException("该用户名已被占用");
        }

        User user = new User();
        user.setAvatarUrl(userRegisterDTO.getAvatarUrl());
        user.setUsername(userRegisterDTO.getUsername());
        user.setPassword(userRegisterDTO.getPassword());

        save(user);

    }

    @Override
    public void loginValidate(UserLoginDTO userLoginDTO) {

        User user = lambdaQuery().eq(User::getUsername, userLoginDTO.getUsername()).one();

        if (user==null) {
            throw new  UserBusinessException("用户名或密码错误");
        }

        boolean matches = bCryptPasswordEncoder.matches(userLoginDTO.getPassword(), user.getPassword());

        if (!matches) {
            throw new UserBusinessException("用户名或密码错误");
        }
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        User user = lambdaQuery().eq(User::getUsername, username).one();

        if (user==null) {
            throw new  UserBusinessException("找不到该用户");
        }

        return org.springframework.security.core.userdetails.User
                .withUsername( user.getUsername() )
                .password(user.getPassword())
                .authorities("USER")
                .build();

    }

    @Override
    public Long getIdByUsername(String username) {

        if (StrUtil.isBlank(username)) {
            throw new UserBusinessException("用户名为空");
        }

        String key = USERNAME_KEY + ":" + username;
        String lockKey = GET_ID_BY_USER_NAME_LOCK + ":" + username;

        String userIdStr;

        int getLockRetryCount = 0; // 记录重试抢锁次数，达到阈值就返回null，防止无限自旋，服务器崩溃。

        // 先查redis缓存，缓存没命中查DB然后存缓存
        do{
            userIdStr = redisTemplate
                    .opsForValue()
                    .get(key);

            // 查到了数据，但是是字符串是empty。说明之前数据库没找到，防止缓存穿透
            if ("".equals(userIdStr)) {
                return null;
            }

            // 如果真实有数据，直接返回
            if( userIdStr!=null ){
                return Long.valueOf(userIdStr);
            }

            // 如果真实查不到，去DB
            if (userIdStr == null) {

                User user = null;

                // 访问DB之前防止缓存击穿，必须加锁
                String lockToken = redisUtil.tryLock(lockKey);
                // 成功获得锁，进行DB操作
                if (lockToken!=null) {

                    try {
                        // 从缓存发现没查到 到 加锁期间 ，可能已经被别人加过锁并完成缓存更新并释放
                        // 所以需要二次检查
                        String recheckedUserIdStr = redisTemplate
                                .opsForValue()
                                .get(key);

                        if ("".equals(recheckedUserIdStr)) {
                            return null;
                        }

                        // 如果前后不一致，直接退出，使用新值
                        if (
                            recheckedUserIdStr!=null &&
                            !recheckedUserIdStr.equals(userIdStr)
                        ) {
                            return Long.valueOf( recheckedUserIdStr );
                        }

                        // 剩下只有一种情况： recheckedUserIdStr 还是 null，继续走下面的流程

                        // 正式更新 DB

                        user = lambdaQuery().eq(
                                User::getUsername,
                                username
                        ).one();

                        // 数据库没找到，放缓存，置空，返回null
                        if (user==null) {
                            redisTemplate.opsForValue()
                                    .set(
                                            key,
                                            "",
                                            RandomUtil.randomTtl(USERNAME_NULL_KEY_EXPIRE_SECONDS)
                                    );

                            return null;
                        }

                        // 数据库找到了，放缓存，返回“值”
                        redisTemplate.opsForValue()
                                .set(
                                        key,
                                        String.valueOf(user.getId()),
                                        RandomUtil.randomTtl(USERNAME_KEY_EXPIRE_SECONDS)
                                );

                        return user.getId();
                    } finally {

                        // 释放锁
                        redisUtil.unlock(
                                lockKey,
                                lockToken
                        );

                    }
                }
                else{
                    // 没有成功获得锁，休息一段时间后继续查缓存
                    try {

                        Thread.sleep(20);
                        getLockRetryCount+=1;

                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }


            }

            // 如果 userIdStr 一直为null，就一直去查缓存
        }while( getLockRetryCount <= GET_ID_BY_USER_NAME_LOCK_MAX_RETRIES );

        return null;

    }

    @Override
    public OnlineStatusVO getOnlineStatus() {

        OnlineStatusVO vo = new OnlineStatusVO();

        // 得到所有在线用户
        // 查 count 表
        Set<Object> keys = redisTemplate.opsForHash()
                .keys(ONLINE_USERS_COUNT_KEY); // 此处取得的key是hash KeyName
        Set<String> count_keys = keys.stream().map(
                key->key.toString()
        ).collect(Collectors.toSet());

        // 查 heartbeat 表
        String pattern = ONLINE_HEARTBEAT_KEY + ":*";
        // 此处取得的key是完整名称
        Set<String> hb_keys = redisTemplate.keys(pattern).stream().map(
                key->key.substring(
                        (ONLINE_HEARTBEAT_KEY+":").length()
                )
        ).collect(Collectors.toSet());

        Set<String> allOnlineSet = new HashSet<>(count_keys);
        allOnlineSet.addAll(hb_keys);

        vo.setTotal((long) allOnlineSet.size());
        vo.setUsernames( new ArrayList<>(allOnlineSet));

        return vo;
    }

    @Override
    public String getUsernameById(Long userId) {

        if (userId == null) {
            return null;
        }

        String key = USERID_KEY + ":" + userId ;

        String lockKey = GET_USER_NAME_BY_ID_LOCK + ":" + userId;

        int lockRetryCount = 0;

        do{
            String username = redisTemplate.opsForValue().get(
                    key
            );

            // 缓存命中
            if ("".equals( username )) {
                return null;
            }

            if( username != null ){
                return username;
            }

            // 缓存未命中。需要查DB，申请锁
            String lockToken = redisUtil.tryLock(lockKey);

            // 申请锁成功
            if (lockToken!=null) {
                try{

                    // 二次检查
                    String recheckUsername = redisTemplate.opsForValue().get(
                            key
                    );

                    // 二次检查发现有值就返回
                    if ("".equals(recheckUsername)) {
                        return null;
                    }

                    if (recheckUsername!=null) {
                        return recheckUsername;
                    }

                    // 最后结果为空，继续操作

                    // 正式操作DB

                    User user = lambdaQuery().eq(
                            User::getId,
                            userId
                    ).one();

                    // 缓存击穿防御
                    if (user==null) {
                        // 如果查不到，就放空值，加TTL
                        redisTemplate.opsForValue().set(
                                key,
                                "",
                                RandomUtil.randomTtl(USERID_NULL_KEY_EXPIRE_SECONDS)
                        );
                        return null;
                    }else{
                        // 查到了，就放缓存
                        username = user.getUsername();

                        redisTemplate.opsForValue().set(
                                key,
                                username,
                                RandomUtil.randomTtl(USERID_KEY_EXPIRE_SECONDS)
                        );

                        return username;
                    }


                }finally {
                    // 兜底解除锁
                    redisUtil.unlock( lockKey, lockToken );
                }
            }
            else // 申请锁失败
            {
                // 睡一会再查缓存，加锁
                try {
                    Thread.sleep(20);
                    lockRetryCount+=1;
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }


        } while ( lockRetryCount < GET_USER_NAME_BY_ID_LOCK_MAX_RETRIES );

        // 达到上限
        return null;

    }


    // TODO 待改造
    @Override
    public Map<Long,String> getUsernamesByIds(List<Long> userIdList) {

        if (userIdList.isEmpty()) {
            return Collections.emptyMap();
        }

        return lambdaQuery().select(
                        User::getUsername,
                        User::getId
                )
                .in(
                        User::getId,
                        userIdList
                ).list().stream()
                .collect(
                        Collectors.toMap(
                                User::getId,
                                User::getUsername
                        )
                );

    }


}
