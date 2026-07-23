package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseAttachment;
import cn.caijiajia.htestconfig.service.KnowledgeBaseAttachmentService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 知识库附件控制器
 */
@RestController
@RequestMapping("/kb/attachment")
public class KnowledgeBaseAttachmentController {

    @Resource
    private KnowledgeBaseAttachmentService knowledgeBaseAttachmentService;

    /**
     * 分页查询附件
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseAttachment>> list(@RequestBody(required = false) KnowledgeBaseAttachment req,
                                                              @RequestParam(defaultValue = "1") int pageNum,
                                                              @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", knowledgeBaseAttachmentService.queryList(req, pageNum, pageSize));
    }

    /**
     * 新增附件
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody KnowledgeBaseAttachment req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseAttachmentService.save(req));
    }

    /**
     * 更新附件
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody KnowledgeBaseAttachment req) {
        knowledgeBaseAttachmentService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 查询附件详情
     */
    @GetMapping("/{id}")
    public CommonResp<KnowledgeBaseAttachment> get(@PathVariable Long id) {
        return CommonRespUtil.success("成功", knowledgeBaseAttachmentService.getById(id));
    }

    /**
     * 删除附件
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseAttachmentService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}


