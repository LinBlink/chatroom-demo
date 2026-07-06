package my.test.chatroombackend.entity.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 3:22 PM
 */
@Data
public class MessageQueryDTO {
    public static final long serialVersionUID = 1L;

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    /**
     * 根据用户 id 查找
     */
    private List<Long> ids;
    private LocalDateTime timeBegin;
    private LocalDateTime timeEnd;

    /**
     * 根据房间号找
     */
    private Long roomId;

    /**
     * 根据时间升序还是降序
     */
    private Boolean timeAsc = false;

}
