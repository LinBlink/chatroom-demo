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

    // USERS
    public static final String USERNAME_KEY = "user:name";
    public static final String USERID_KEY = "user:id";

    // ONLINE USERS
    public static final String ONLINE_USERS_COUNT_KEY = "online:users:count";
    public static final String ONLINE_HEARTBEAT_KEY = "online:heartbeat";

    // CHATROOM MEMBERS
    public static final String ROOM_MEMBERS_KEY = "room:members";
    public static final String ROOM_ONLINE_MEMBERS_KEY = "room:online_members";

    // MESSAGES
    public static final String MESSAGE_EXISTS_KEY = "message:exist";
    public static final int MESSAGE_TTL_S = 120;

    // SUBSCRIPTIONS
    public static final String WS_SUBSCRIPTION = "ws:sub";

}
