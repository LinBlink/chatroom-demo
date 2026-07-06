package my.test.chatroombackend.websocket.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/5/2026 8:04 下午
 */
@Slf4j
@ControllerAdvice
public class WebSocketExceptionHandleController {

    @MessageExceptionHandler(Exception.class)
    @SendToUser("/queue/errors")
    public String handle(Exception e) {
        log.info(
                "用户访问聊天室时被拒绝"
        );
        return e.getMessage();
    }

}

