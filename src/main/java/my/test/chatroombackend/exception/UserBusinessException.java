package my.test.chatroombackend.exception;

import lombok.RequiredArgsConstructor;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/3/2026 11:23 PM
 */

public class UserBusinessException extends RuntimeException {
    public UserBusinessException(String message) {
        super(message);
    }
}
