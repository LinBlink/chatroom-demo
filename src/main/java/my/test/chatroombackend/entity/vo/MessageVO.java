package my.test.chatroombackend.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/6/2026 4:00 下午
 */
@Data
public class MessageVO {

    private static final long serialVersionUID = 1L;

    private Long senderId;

    private String senderName;

    private Long roomId;

    private String content;

    private LocalDateTime createdAt;

}
