package my.test.chatroombackend.controller;


import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.dto.MessageQueryDTO;
import my.test.chatroombackend.entity.po.Message;
import my.test.chatroombackend.entity.vo.MessageVO;
import my.test.chatroombackend.entity.vo.Result;
import my.test.chatroombackend.entity.vo.ResultPage;
import my.test.chatroombackend.service.IMessageService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author LocrianFifth
 * @since 2026-07-04
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/message")
@Tag(name = "消息控制器")
public class MessageController {

    private final IMessageService messageService;

    @PostMapping
    public Result<ResultPage<MessageVO>> queryMessage(
            @RequestBody
            MessageQueryDTO
            messageQuery
    ){
        ResultPage<MessageVO> rp = messageService.queryMessage(
                messageQuery
        );

        return Result.success(
                rp
        );
    }


}
