package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.ChatGenerateTestcase;
import cn.caijiajia.htestconfig.service.ChatGenerateTestcaseService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 用例生成功能控制器
 */
@RestController
@RequestMapping("/chat/testcase")
public class ChatGenerateTestcaseController {

    @Resource
    private ChatGenerateTestcaseService chatGenerateTestcaseService;

    /**
     * 分页查询用例
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<ChatGenerateTestcase>> list(@RequestBody(required = false) ChatGenerateTestcase req,
                                                           @RequestParam(defaultValue = "1") int pageNum,
                                                           @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", chatGenerateTestcaseService.queryList(req, pageNum, pageSize));
    }

    /**
     * 新增用例
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody ChatGenerateTestcase req) {
        return CommonRespUtil.success("新增成功", chatGenerateTestcaseService.save(req));
    }

    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody ChatGenerateTestcase req) {
        chatGenerateTestcaseService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询用例详情
     */
    @GetMapping("/{id}")
    public CommonResp<ChatGenerateTestcase> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", chatGenerateTestcaseService.getById(id));
    }

    /**
     * 删除用例
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        chatGenerateTestcaseService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


