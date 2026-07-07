package my.test.chatroombackend.constants;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 5:27 PM
 */
public class RedisConstants {

    /*
     * USERS
     */
    public static final String USERNAME_KEY = "user:name"; // string
    public static final String USERID_KEY = "user:id"; // string
    public static final int USERID_NULL_KEY_EXPIRE_SECONDS = 60;
    public static final int USERID_KEY_EXPIRE_SECONDS = 60*30;
    public static final int USERNAME_NULL_KEY_EXPIRE_SECONDS = 60;
    public static final int USERNAME_KEY_EXPIRE_SECONDS = 60*30;

    /*
     * USERS_REDIS_LOCK
     */
    public static final String GET_ID_BY_USER_NAME_LOCK = "lock:getIdByUsername";
    public static final int GET_ID_BY_USER_NAME_LOCK_MAX_RETRIES = 10;

    public static final String GET_USER_NAME_BY_ID_LOCK = "lock:getUsernameById";
    public static final int GET_USER_NAME_BY_ID_LOCK_MAX_RETRIES = 10;

    /*
     * RATE_CONTROL
     */
    public static final String RATE_USER_MESSAGE = "rate:user:message";

    /*
     * ONLINE USERS
     */
    public static final String ONLINE_USERS_COUNT_KEY = "online:users:count";
    public static final String ONLINE_HEARTBEAT_KEY = "online:heartbeat";
    public static final Integer ONLINE_HEARTBEAT_TTL_SECOND = 30; //s


    /*
     * CHATROOM MEMBERS
     */
    public static final String ROOM_MEMBERS_KEY = "room:members";
    public static final String ROOM_ONLINE_MEMBERS_KEY = "room:online_members";

    /*
     * MESSAGES
     */
    public static final String MESSAGE_EXISTS_KEY = "message:exist";
    public static final int MESSAGE_TTL_S = 120;

    /*
     * SUBSCRIPTIONS
     */
    public static final String WS_SUBSCRIPTION = "ws:sub";

}
