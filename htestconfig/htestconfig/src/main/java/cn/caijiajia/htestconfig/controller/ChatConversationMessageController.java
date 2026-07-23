package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.ChatConversationMessage;
import cn.caijiajia.htestconfig.dto.chat.req.ChatConversationMessageReq;
import cn.caijiajia.htestconfig.service.ChatConversationMessageService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 会话消息控制器
 * 提供消息的增删改查接口
 */
@RestController
@RequestMapping("/chat/conversation/message")
public class ChatConversationMessageController {

    @Resource
    private ChatConversationMessageService chatConversationMessageService;

    /**
     * 分页查询消息列表
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<ChatConversationMessage>> list(@RequestBody(required = false) ChatConversationMessageReq req) {
        return CommonRespUtil.success("成功", chatConversationMessageService.queryList(req));
    }

    /**
     * 新增消息
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody ChatConversationMessage req) {
        return CommonRespUtil.success("新增成功", chatConversationMessageService.save(req));
    }

    /**
     * 更新消息
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody ChatConversationMessage req) {
        chatConversationMessageService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询消息详情
     */
    @GetMapping("/assistant/{messageKey}")
    public CommonResp<ChatConversationMessage> getByAssistantMessageKey(@PathVariable String messageKey) {
        return CommonRespUtil.success("成功", chatConversationMessageService.getByAssistantMessageKey(messageKey));
    }

    /**
     * 删除消息
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        chatConversationMessageService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


