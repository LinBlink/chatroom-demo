package my.test.chatroombackend.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/3/2026 10:32 PM
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {

    private static final long serialVersionUID = 1L;

    private Integer code;

    private String message;

    private T data;


    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    public static <T> Result<T> success(String message) {
        return new Result<>(200, message, null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(500, message, null);
    }

    public static <T> Result<T> fail(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> fail() {
        return new Result<>(500, "服务器繁忙，请稍后再试", null);
    }

}
