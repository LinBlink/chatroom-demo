package my.test.chatroombackend.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/3/2026 10:32 PM
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultPage<T> {

    private static final long serialVersionUID = 1L;

    private Integer total;

    private List<T> records;

}
