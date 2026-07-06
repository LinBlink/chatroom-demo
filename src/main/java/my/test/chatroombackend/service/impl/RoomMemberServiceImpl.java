package my.test.chatroombackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.po.RoomMember;
import my.test.chatroombackend.mapper.RoomMemberMapper;
import my.test.chatroombackend.service.IRoomMemberService;
import my.test.chatroombackend.service.IUserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

import static my.test.chatroombackend.constants.RedisConstants.ROOM_MEMBERS_KEY;
import static my.test.chatroombackend.constants.RedisConstants.ROOM_ONLINE_MEMBERS_KEY;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-05
 */
@Service
@RequiredArgsConstructor
public class RoomMemberServiceImpl extends ServiceImpl<RoomMemberMapper, RoomMember> implements IRoomMemberService {

    private final IUserService userService;

    private final StringRedisTemplate redisTemplate;

    private Boolean redisRemoveRoom( Long roomId ){
        return redisTemplate.delete(
                ROOM_MEMBERS_KEY + ":" + roomId
        );
    }

    @Override
    public void joinRoom(Long userId, Long roomId) {

        RoomMember roomMember = new RoomMember();
        roomMember.setRoomId(roomId);
        roomMember.setUserId(userId);

        // Redis 要求高一致性
        /**
         *
         * 刚上来先检查 Redis，该用户有没有 join 该 room
         * 已经join 直接返回
         * 没有join 数据库写操作JOIN
         *      先写DB还是先写 Redis
         *      先写DB
         *          Redis 挂了怎么办
         *      先写Redis
         *          DB 挂了怎么办
         * 最终解决方案
         *      cache-aside 旁路缓存
         *      更新DB + 删除缓存
         *
         */
        // 加入房间，先写DB，再删缓存

        try {

            // 写DB
            save( roomMember );

            // 删缓存
            redisRemoveRoom( roomId );


        } catch (DuplicateKeyException e) {
            log.error("用户重复加入房间");
        }

    }

    @Override
    public void leaveRoom(Long userId, Long roomId) {

        // 写DB
        remove(
                new LambdaQueryWrapper<RoomMember>()
                        .eq(RoomMember::getRoomId, roomId)
                        .eq(RoomMember::getUserId,userId)
        );

        // 删缓存
        redisRemoveRoom( roomId );

    }

    @Override
    public Boolean checkIfRoomJoined(Long userId, Long roomId) {
        String key = ROOM_MEMBERS_KEY + ":" + roomId;

        // 判断缓存里有没有，没有就把数据捞出来存到缓存
        getRoomUserIds(roomId);

        // 从缓存读
        return redisTemplate.opsForSet().isMember(
               key , String.valueOf(userId)
        );
    }

    // 查询某个房间所有的用户
    @Override
    public List<Long> getRoomUserIds(Long roomId) {

        String key = ROOM_MEMBERS_KEY + ":" + roomId;

        // 先看 key 在不在。如果不在，说明数据库的内容没放缓存
        Boolean keyExists = redisTemplate.hasKey(
                key
        );

        // 如果数据库的内容没有放缓存，赶紧把数据库的内容放缓存里
        if (!keyExists) {

            // 先从数据库读
            List<String> userIdList = lambdaQuery()
                    .eq(
                            RoomMember::getRoomId,
                            roomId
                    ).list()
                    .stream()
                    .map(
                            member
                                    ->
                                    String.valueOf(
                                            member.getUserId()
                                    )
                    ).toList();

            // 数据库不空放缓存
            if (!userIdList.isEmpty()) {
                redisTemplate.opsForSet()
                        .add(
                                key,
                                userIdList.toArray(
                                        new String[0]
                                )
                        );

                // 然后返回数据
                return userIdList.stream()
                        .map(
                                Long::valueOf
                        ).toList();
            }

            // 数据为空返回空集合
            return Collections.emptyList();

        }

        // 如果数据库内容放缓存了，直接从缓存查

        return redisTemplate.opsForSet()
                .members(
                        key
                ).stream()
                .map(
                        Long::valueOf
                ).toList();
    }


    @Override
    public List<String> getRoomOnlineUsers(Long roomId) {

        String key = ROOM_ONLINE_MEMBERS_KEY + ":" + roomId;

        List<String> userIds = redisTemplate.opsForHash().keys(
                key
        ).stream().map(
                String::valueOf
        ).toList();

        if (userIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> usernames = new ArrayList<>( userIds.size() );

        for (String userIdStr : userIds) {
            usernames.add( userService.getUsernameById(
                    Long.valueOf( userIdStr )
            ) );
        }

        return usernames;

    }


}
