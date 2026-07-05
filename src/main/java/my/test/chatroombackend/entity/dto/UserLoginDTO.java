package my.test.chatroombackend.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * @description:
 * @author: LOCRIAN_V
 * @date: 7/4/2026 7:36 AM
 */
@Data
public class UserLoginDTO {
    public static final long serialVersionUID = 1L;

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 20, message = "密码长度必须在6-20位之间")
    private String password;

}
