package my.test.chatroombackend.entity.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 5:23 PM
 */
@Data
public class OnlineStatusVO implements Serializable {

    private static final long  serialVersionUID = 1L;


    private Long total ;
    private List<String> usernames;
}
