package my.test.chatroombackend.exception;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 9:34 AM
 */
public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
