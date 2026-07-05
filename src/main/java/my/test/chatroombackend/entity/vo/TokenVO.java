package my.test.chatroombackend.entity.vo;

import lombok.Data;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 7:37 AM
 */
@Data
public class TokenVO {
    public static final long serialVersionUID = 1L;

    String accessToken;
    String refreshToken;

}
