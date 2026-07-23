package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFeature;
import cn.caijiajia.htestconfig.service.KnowledgeBaseFeatureService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 知识库特性控制器
 */
@RestController
@RequestMapping("/kb/feature")
public class KnowledgeBaseFeatureController {

    @Resource
    private KnowledgeBaseFeatureService knowledgeBaseFeatureService;

    /**
     * 分页查询特性
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseFeature>> list(@RequestBody(required = false) KnowledgeBaseFeature req,
                                                           @RequestParam(defaultValue = "1") int pageNum,
                                                           @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", knowledgeBaseFeatureService.queryList(req, pageNum, pageSize));
    }

    /**
     * 新增特性
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody KnowledgeBaseFeature req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseFeatureService.save(req));
    }

    /**
     * 更新特性
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody KnowledgeBaseFeature req) {
        knowledgeBaseFeatureService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询特性详情
     */
    @GetMapping("/{id}")
    public CommonResp<KnowledgeBaseFeature> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseFeatureService.getById(id));
    }

    /**
     * 删除特性
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseFeatureService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


