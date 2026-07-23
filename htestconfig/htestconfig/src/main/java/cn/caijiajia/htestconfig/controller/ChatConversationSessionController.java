package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.dto.chat.req.ChatConversationSessionResetReq;
import cn.caijiajia.htestconfig.dto.chat.resp.ChatConversationSessionAndMessageResp;
import cn.caijiajia.htestconfig.service.ChatConversationSessionService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 会话控制器
 */
@RestController
@RequestMapping("/chat/conversation/session")
public class ChatConversationSessionController {

    @Resource
    private ChatConversationSessionService chatConversationSessionService;

    @GetMapping("/current")
    public CommonResp<ChatConversationSessionAndMessageResp> getCurrent(@RequestParam(value = "userName", required = false) String userName) {
        return CommonRespUtil.success("成功", chatConversationSessionService.getCurrentConversationSession(userName));
    }

    @PostMapping("/reset")
    public CommonResp<ChatConversationSessionAndMessageResp> resetCurrent(@RequestBody ChatConversationSessionResetReq req) {
        return CommonRespUtil.success("成功", chatConversationSessionService.resetCurrentConversationSession(req));
    }

    @PostMapping("/update")
    public CommonResp<Integer> updateCurrent(@RequestBody ChatConversationSessionResetReq req) {
        return CommonRespUtil.success("成功", chatConversationSessionService.updateCurrentConversationSession(req));
    }
}


