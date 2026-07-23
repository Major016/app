package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseSource;
import cn.caijiajia.htestconfig.service.KnowledgeBaseSourceService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 知识库来源控制器
 */
@RestController
@RequestMapping("/kb/source")
public class KnowledgeBaseSourceController {

    @Resource
    private KnowledgeBaseSourceService knowledgeBaseSourceService;

    /**
     * 分页查询来源
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseSource>> list(@RequestBody(required = false) KnowledgeBaseSource req,
                                                          @RequestParam(defaultValue = "1") int pageNum,
                                                          @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", knowledgeBaseSourceService.queryList(req, pageNum, pageSize));
    }

    /**
     * 新增来源
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody KnowledgeBaseSource req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseSourceService.save(req));
    }

    /**
     * 更新来源
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody KnowledgeBaseSource req) {
        knowledgeBaseSourceService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询来源详情
     */
    @GetMapping("/{id}")
    public CommonResp<KnowledgeBaseSource> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseSourceService.getById(id));
    }

    /**
     * 删除来源
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseSourceService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


