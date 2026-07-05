package my.test.chatroombackend.controller;


import lombok.RequiredArgsConstructor;
import my.test.chatroombackend.entity.dto.MessageQueryDTO;
import my.test.chatroombackend.entity.po.Message;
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
public class MessageController {

    private final IMessageService messageService;

    @PostMapping
    public Result<ResultPage<Message>> queryMessage(
            @RequestBody
            MessageQueryDTO
            messageQuery
    ){
        ResultPage<Message> rp =  messageService.queryMessage(
                messageQuery
        );

        return Result.success(
                rp
        );
    }

}
