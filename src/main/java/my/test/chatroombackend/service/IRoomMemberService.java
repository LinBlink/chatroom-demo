package my.test.chatroombackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import my.test.chatroombackend.entity.po.RoomMember;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-05
 */
public interface IRoomMemberService extends IService<RoomMember> {

    void joinRoom(Long userId, Long roomId);

    void leaveRoom(Long idByUsername, Long roomId);

    Boolean checkIfRoomJoined(Long userId, Long roomId);

    List<Long> getRoomUserIds(Long roomId);

    List<String> getRoomOnlineUsers(Long roomId);
}
