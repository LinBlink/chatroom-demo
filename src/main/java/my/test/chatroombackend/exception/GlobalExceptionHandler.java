package my.test.chatroombackend.exception;

import lombok.extern.slf4j.Slf4j;
import my.test.chatroombackend.entity.vo.Result;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/3/2026 11:13 PM
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.warn("⚠捕获到用户传入参数异常", e);
        return Result.fail(e.getBindingResult().getFieldError().getDefaultMessage());
    }

    @ExceptionHandler(UserBusinessException.class)
    public Result<Void> handleUserBusinessException(UserBusinessException e) {
        log.warn("⚠捕获到用户服务异常", e);
        return Result.fail(e.getMessage());
    }

    @ExceptionHandler(AuthException.class)
    public Result<Void> handleAuthBusinessException(AuthException e) {
        log.warn("⚠捕获到认证服务异常", e);
        return Result.fail(401, e.getMessage());
    }


    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.warn("⚠捕获到异常", e);
        return Result.fail("服务器繁忙，请稍后再试");
    }

}
