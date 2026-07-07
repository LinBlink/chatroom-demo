package my.test.chatroombackend.websocket.controller;

import lombok.extern.slf4j.Slf4j;
import my.test.chatroombackend.websocket.exception.RateLimitException;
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


    @MessageExceptionHandler(RateLimitException.class)
    @SendToUser("/queue/errors")
    public String handleRateLimitException(RateLimitException e){
        log.warn("⚠ 用户请求太频繁，触发限流");
        return e.getMessage();
    }

    @MessageExceptionHandler(Exception.class)
    @SendToUser("/queue/errors")
    public String handleException(Exception e) {
        log.info(
                "用户访问聊天室时被拒绝"
        );
        return e.getMessage();
    }

}

