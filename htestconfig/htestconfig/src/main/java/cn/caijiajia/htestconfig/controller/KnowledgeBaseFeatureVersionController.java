package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFeatureVersion;
import cn.caijiajia.htestconfig.service.KnowledgeBaseFeatureVersionService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 知识库特性版本控制器
 */
@RestController
@RequestMapping("/kb/feature-version")
public class KnowledgeBaseFeatureVersionController {

    @Resource
    private KnowledgeBaseFeatureVersionService knowledgeBaseFeatureVersionService;

    /**
     * 分页查询功能点版本
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseFeatureVersion>> list(@RequestBody(required = false) KnowledgeBaseFeatureVersion req,
                                                                  @RequestParam(defaultValue = "1") int pageNum,
                                                                  @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", knowledgeBaseFeatureVersionService.queryList(req, pageNum, pageSize));
    }

    @GetMapping("/feature/{id}")
    public CommonResp<List<KnowledgeBaseFeatureVersion>> listByFunctionId(@PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseFeatureVersionService.listByFunctionId(id));
    }

    /**
     * 新增功能点版本
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody KnowledgeBaseFeatureVersion req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseFeatureVersionService.save(req));
    }

    /**
     * 更新功能点版本
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody KnowledgeBaseFeatureVersion req) {
        knowledgeBaseFeatureVersionService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询功能点版本详情
     */
    @GetMapping("/{featureId}/{id}")
    public CommonResp<KnowledgeBaseFeatureVersion> get(@PathVariable Long featureId, @PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseFeatureVersionService.getById(featureId, id));
    }

    /**
     * 删除功能点版本
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseFeatureVersionService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


