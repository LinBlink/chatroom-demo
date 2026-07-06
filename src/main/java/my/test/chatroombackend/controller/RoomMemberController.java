package my.test.chatroombackend.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.vo.Result;
import my.test.chatroombackend.service.IRoomMemberService;
import my.test.chatroombackend.service.IUserService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-05
 */
@RestController
@RequestMapping("/room")
@Tag(name="群组成员控制器")
@RequiredArgsConstructor
public class RoomMemberController {

    private final IRoomMemberService roomMemberService;
    private final IUserService userService;

    @PostMapping("/{roomId}/join")
    public Result<Void> joinRoom(
            @PathVariable("roomId")
            Long roomId
    ){

        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        roomMemberService.joinRoom(
                userService.getIdByUsername(username),
                roomId );

        return Result.success();

    }

    @PostMapping("/{roomId}/leave")
    public Result<Void> leaveRoom(
            @PathVariable("roomId")
            Long roomId
    ){
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        roomMemberService.leaveRoom(
                userService.getIdByUsername(username),
                roomId );

        return Result.success();
    }

    @Operation( summary = "得到聊天室在线用户")
    @GetMapping("/{roomId}/online-users")
    public Result<List<String>> getRoomOnlineUsers(
            @PathVariable("roomId") Long roomId
    ){
        List<String> onlineUsers =  roomMemberService.getRoomOnlineUsers( roomId );

        return Result.success( onlineUsers );

    }
}
