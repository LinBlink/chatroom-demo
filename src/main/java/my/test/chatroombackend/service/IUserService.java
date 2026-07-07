package my.test.chatroombackend.service;

import my.test.chatroombackend.entity.dto.UserLoginDTO;
import my.test.chatroombackend.entity.dto.UserRegisterDTO;
import my.test.chatroombackend.entity.po.User;
import com.baomidou.mybatisplus.extension.service.IService;
import my.test.chatroombackend.entity.vo.OnlineStatusVO;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-03
 */
public interface IUserService extends IService<User> {

    void saveUser(UserRegisterDTO userRegisterDTO);

    void loginValidate(UserLoginDTO userLoginDTO);

    UserDetails loadUserByUsername(String username);

    Long getIdByUsername(String username);

    OnlineStatusVO getOnlineStatus();


    String getUsernameById(Long userId);

    Map<Long,String> getUsernamesByIds(List<Long> userIdList);
}
