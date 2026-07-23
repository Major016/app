package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFunction;
import cn.caijiajia.htestconfig.service.KnowledgeBaseFunctionService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 知识库功能控制器
 */
@RestController
@RequestMapping("/kb/function")
public class KnowledgeBaseFunctionController {

    @Resource
    private KnowledgeBaseFunctionService knowledgeBaseFunctionService;

    /**
     * 分页查询功能
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseFunction>> list(@RequestBody(required = false) KnowledgeBaseFunction req,
                                                            @RequestParam(defaultValue = "1") int pageNum,
                                                            @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", knowledgeBaseFunctionService.queryList(req, pageNum, pageSize));
    }

    /**
     * 新增功能
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody KnowledgeBaseFunction req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseFunctionService.save(req));
    }

    /**
     * 更新功能
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody KnowledgeBaseFunction req) {
        knowledgeBaseFunctionService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询功能详情
     */
    @GetMapping("/{id}")
    public CommonResp<KnowledgeBaseFunction> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseFunctionService.getById(id));
    }

    /**
     * 删除功能
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseFunctionService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


