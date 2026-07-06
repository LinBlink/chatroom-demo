package my.test.chatroombackend.entity.dto;

import lombok.Data;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 12:11 AM
 */
@Data
public class ChatMessageDTO {

    public static final long serialVersionUID = 1L;

    private String sender;
    private String content;
    private Long roomId;
}
