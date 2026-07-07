package my.test.chatroombackend.websocket.exception;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/7/2026 7:28 PM
 */
public class RateLimitException extends RuntimeException {

    public RateLimitException(String message){
        super(message);
    }

}
