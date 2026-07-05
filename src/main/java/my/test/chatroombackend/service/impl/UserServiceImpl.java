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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static my.test.chatroombackend.constants.RedisConstants.ONLINE_HEARTBEAT_KEY;
import static my.test.chatroombackend.constants.RedisConstants.ONLINE_USERS_COUNT_KEY;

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

        return lambdaQuery().eq(
                User::getUsername,
                username
        ).one().getId();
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


}
