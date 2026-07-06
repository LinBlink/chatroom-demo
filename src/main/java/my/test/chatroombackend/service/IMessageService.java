package my.test.chatroombackend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import my.test.chatroombackend.entity.dto.MessageQueryDTO;
import my.test.chatroombackend.entity.po.Message;
import my.test.chatroombackend.entity.vo.MessageVO;
import my.test.chatroombackend.entity.vo.ResultPage;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-04
 */
public interface IMessageService extends IService<Message> {

    ResultPage<MessageVO> queryMessage(MessageQueryDTO messageQuery);
}
