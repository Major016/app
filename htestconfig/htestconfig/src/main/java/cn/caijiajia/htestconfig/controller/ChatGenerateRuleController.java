package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.ChatGenerateRule;
import cn.caijiajia.htestconfig.dto.chat.req.ChatGenerateRuleListReq;
import cn.caijiajia.htestconfig.service.ChatGenerateRuleService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 自动生成规则控制器
 */
@RestController
@RequestMapping("/chat/generate/rule")
public class ChatGenerateRuleController {

    @Resource
    private ChatGenerateRuleService chatGenerateRuleService;

    /**
     * 分页查询规则
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<ChatGenerateRule>> list(@RequestBody(required = false) ChatGenerateRuleListReq req) {
        return CommonRespUtil.success("成功", chatGenerateRuleService.queryList(req));
    }

    /**
     * 新增规则
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody ChatGenerateRule req) {
        return CommonRespUtil.success("新增成功", chatGenerateRuleService.save(req));
    }

    /**
     * 更新规则
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody ChatGenerateRule req) {
        chatGenerateRuleService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询规则详情
     */
    @GetMapping("/{id}")
    public CommonResp<ChatGenerateRule> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", chatGenerateRuleService.getById(id));
    }

    /**
     * 删除规则
     */
    @PostMapping("/delete/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        chatGenerateRuleService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }

    /**
     * 根据消息ID查询规则列表
     */
    @GetMapping("/message/{messageId}")
    public CommonResp<List<ChatGenerateRule>> getByMessageId(@PathVariable Long messageId) {
        return CommonRespUtil.success("成功", chatGenerateRuleService.getByMessageId(messageId));
    }

    @GetMapping("/accept/{id}")
    public CommonResp<String> accept(@PathVariable Long id) {
        chatGenerateRuleService.accept(id);
        return CommonRespUtil.success("操作成功");
    }


    @GetMapping("/extract/rule")
    public CommonResp<String> extractRulesToJson(@RequestParam(value = "chatTypes", required = false) List<String> chatTypes,
                                                 @RequestParam(value = "role", required = false) String role) {
        chatGenerateRuleService.extractRulesToJson(chatTypes, role);
        return CommonRespUtil.success("成功");
    }

    @GetMapping("/{messageKey}/rules")
    public CommonResp<String> generateRules(@PathVariable String messageKey) throws Exception {
        chatGenerateRuleService.generateRules(messageKey);
        return CommonRespUtil.success("成功");
    }
}
