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

        String key = USERNAME_KEY ;

        // 先查redis缓存，缓存没命中查DB然后存缓存
        String userIdStr = (String)redisTemplate.opsForHash()
                .get(
                        key,
                        username
                );

        Long userId;

        if (
                // 空判断和数字判断一起写
                !StrUtil.isNumeric(userIdStr)
        ) {

            userId = lambdaQuery().eq(
                    User::getUsername,
                    username
            ).one().getId();

            redisTemplate.opsForHash()
                    .put(
                            key,
                            username,
                            String.valueOf(userId)
                    );

            return userId;
        }

        return Long.valueOf( userIdStr );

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

        String key = USERID_KEY ;

        // 先查redis缓存，缓存没命中查DB然后存缓存
        String username = (String)redisTemplate.opsForHash()
                .get(
                        key,
                        String.valueOf( userId )
                );

        if (
                username == null || StrUtil.isBlank(username)
        ) {

            username = lambdaQuery().eq(
                    User::getId,
                    userId
            ).one().getUsername();

            redisTemplate.opsForHash()
                    .put(
                            key,
                            String.valueOf(userId),
                            username
                    );

            return username;
        }

        return username;
    }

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
