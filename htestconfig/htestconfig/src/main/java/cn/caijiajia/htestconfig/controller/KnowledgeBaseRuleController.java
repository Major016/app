package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseRule;
import cn.caijiajia.htestconfig.service.KnowledgeBaseRuleService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 知识库规则控制器
 */
@RestController
@RequestMapping("/kb/rule")
public class KnowledgeBaseRuleController {

    @Resource
    private KnowledgeBaseRuleService knowledgeBaseRuleService;

    /**
     * 分页查询规则
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseRule>> list(@RequestBody(required = false) KnowledgeBaseRule req,
                                                        @RequestParam(defaultValue = "1") int pageNum,
                                                        @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", knowledgeBaseRuleService.queryList(req, pageNum, pageSize));
    }

    /**
     * 新增规则
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody KnowledgeBaseRule req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseRuleService.save(req));
    }

    /**
     * 更新规则
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody KnowledgeBaseRule req) {
        knowledgeBaseRuleService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询规则详情
     */
    @GetMapping("/{id}")
    public CommonResp<KnowledgeBaseRule> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseRuleService.getById(id));
    }

    /**
     * 删除规则
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseRuleService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


