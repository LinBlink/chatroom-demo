package my.test.chatroombackend.service.impl;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.dto.MessageQueryDTO;
import my.test.chatroombackend.entity.po.Message;
import my.test.chatroombackend.entity.vo.MessageVO;
import my.test.chatroombackend.entity.vo.ResultPage;
import my.test.chatroombackend.mapper.MessageMapper;
import my.test.chatroombackend.service.IMessageService;
import my.test.chatroombackend.service.IUserService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-04
 */
@Service
@RequiredArgsConstructor
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements IMessageService {

    private final IUserService userService;

    @Override
    public ResultPage<MessageVO> queryMessage(MessageQueryDTO messageQuery) {

        Page<Message> messagePage = new Page<>(
                messageQuery.getPageNo(),
                messageQuery.getPageSize()
        );

        OrderItem orderItem = new OrderItem();
        orderItem.setAsc(
                messageQuery.getTimeAsc() != null && messageQuery.getTimeAsc()
        );
        orderItem.setColumn("created_at");

        OrderItem orderItem2 = new OrderItem();
        orderItem2.setAsc(
                messageQuery.getTimeAsc() != null && messageQuery.getTimeAsc());
        orderItem2.setColumn("id");

        messagePage.addOrder(orderItem, orderItem2);

        Page<Message> resultPage = lambdaQuery()
                // ids 不为空，根据 id找
                .in(
                        messageQuery.getIds() != null &&
                        !messageQuery.getIds().isEmpty()
                        ,
                        Message::getSenderId,
                        messageQuery.getIds()
                )
                .eq(
                        messageQuery.getRoomId() != null,
                        Message::getRoomId,
                        messageQuery.getRoomId()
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

        ResultPage<MessageVO> messageResultPage = new ResultPage<>();

        messageResultPage.setTotal( (int) resultPage.getTotal());

        // distinct 是一个好优化
        List<Long> userIdList = resultPage.getRecords().stream().map(
                Message::getSenderId
        ).distinct().toList();

        Map<Long, String> usernameIdMap = userService.getUsernamesByIds(userIdList);


        messageResultPage.setRecords(
                resultPage.getRecords()
                        .stream()
                        .map(
                                record -> {
                                    MessageVO messageVO = new MessageVO();
                                    messageVO.setSenderId(record.getSenderId());
                                    messageVO.setSenderName(
                                            usernameIdMap.get(
                                                    record.getSenderId()
                                            )
                                    );
                                    messageVO.setRoomId(record.getRoomId());
                                    messageVO.setContent(record.getContent());
                                    messageVO.setCreatedAt(record.getCreatedAt());
                                    return messageVO;
                                }
                        ).toList()
        );

        return messageResultPage;
    }
}
