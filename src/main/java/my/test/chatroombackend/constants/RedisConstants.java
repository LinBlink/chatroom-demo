package my.test.chatroombackend.constants;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 5:27 PM
 */
public class RedisConstants {

    /*SETTINGS*/
    public static final Integer ONLINE_HEARTBEAT_TTL_SECOND = 30; //s

    /*STRINGS*/
    // ONLINE USERS
    public static final String ONLINE_USERS_COUNT_KEY = "online:users:count";
    public static final String ONLINE_HEARTBEAT_KEY = "online:heartbeat";

    // MESSAGES
    public static final String MESSAGE_EXISTS_KEY = "message:exist";
    public static final int MESSAGE_TTL_S = 100;

}
