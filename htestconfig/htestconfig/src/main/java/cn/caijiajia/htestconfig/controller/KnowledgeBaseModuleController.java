package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.common.vo.KnowledgeBaseModuleVO;
import cn.caijiajia.htestconfig.dto.kb.QueryKnowledgeBaseModuleReq;
import cn.caijiajia.htestconfig.dto.kb.QueryModuleTreeReq;
import cn.caijiajia.htestconfig.common.req.SaveKnowledgeBaseModuleReq;
import cn.caijiajia.htestconfig.common.req.UpdateKnowledgeBaseModuleReq;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseModule;
import cn.caijiajia.htestconfig.dto.kb.resp.KnowledgeBaseModuleTreeResp;
import cn.caijiajia.htestconfig.service.KnowledgeBaseModuleService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 知识库模块控制器
 */
@RestController
@RequestMapping("/kb/module")
public class KnowledgeBaseModuleController {

    @Resource
    private KnowledgeBaseModuleService knowledgeBaseModuleService;

    /**
     * 分页查询模块
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseModule>> list(@RequestBody(required = false) QueryKnowledgeBaseModuleReq req) {
        if (req == null) {
            req = new QueryKnowledgeBaseModuleReq();
        }
        return CommonRespUtil.success("成功", knowledgeBaseModuleService.queryList(req));
    }

    /**
     * 新增模块
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody SaveKnowledgeBaseModuleReq req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseModuleService.save(req));
    }

    /**
     * 更新模块
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody UpdateKnowledgeBaseModuleReq req) {
        knowledgeBaseModuleService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询模块详情
     */
    @GetMapping("/{id}")
    public CommonResp<KnowledgeBaseModule> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseModuleService.getById(id));
    }

    /**
     * 删除模块
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseModuleService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }

    /**
     * 查询模块-功能-功能点三级树结构
     * @param req 查询参数
     * @return 模块树列表
     */
    @PostMapping("/tree")
    public CommonResp<List<KnowledgeBaseModuleTreeResp>> getTree(@RequestBody QueryModuleTreeReq req) {
        return CommonRespUtil.success("查询成功", 
                knowledgeBaseModuleService.getModuleFunctionFeatureTree(
                        req.getProductId(), 
                        req.getModuleName(), 
                        req.getFunctionName()));
    }
}


