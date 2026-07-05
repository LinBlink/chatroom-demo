package my.test.chatroombackend.service.impl;

import cn.hutool.db.PageResult;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import my.test.chatroombackend.entity.dto.MessageQueryDTO;
import my.test.chatroombackend.entity.po.Message;
import my.test.chatroombackend.entity.vo.ResultPage;
import my.test.chatroombackend.mapper.MessageMapper;
import my.test.chatroombackend.service.IMessageService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import my.test.chatroombackend.service.IUserService;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-04
 */
@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

    private IUserService userService;

    @Override
    public ResultPage<Message> queryMessage(MessageQueryDTO messageQuery) {

        Page<Message> messagePage = new Page<>(
                messageQuery.getPageNo(),
                messageQuery.getPageSize()
        );

        OrderItem orderItem = new OrderItem();
        orderItem.setAsc(
                messageQuery.getTimeAsc() != null && messageQuery.getTimeAsc()
        );
        orderItem.setColumn("created_at");

        messagePage.addOrder( orderItem );

        Page<Message> resultPage = lambdaQuery()
                // ids 不为空，根据 id找
                .in(
                        messageQuery.getIds() != null &&
                        !messageQuery.getIds().isEmpty()
                        ,
                        Message::getSenderId,
                        messageQuery.getIds()
                )
                .ge(
                        messageQuery.getTimeBegin() != null,
                        Message::getCreatedAt,
                        messageQuery.getTimeBegin()
                ).le(
                        messageQuery.getTimeEnd() != null,
                        Message::getCreatedAt,
                        messageQuery.getTimeEnd()
                ).page(
                        messagePage
                );

        ResultPage<Message> messageResultPage = new ResultPage<>();

        messageResultPage.setTotal( (int) resultPage.getTotal());

        messageResultPage.setRecords(
                resultPage.getRecords()
        );

        return messageResultPage;
    }
}
