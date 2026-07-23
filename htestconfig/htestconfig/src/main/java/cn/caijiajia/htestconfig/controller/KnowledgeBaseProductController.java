package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.common.vo.SyncStatusVo;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseProduct;
import cn.caijiajia.htestconfig.dto.kb.resp.KnowledgeBaseProductTreeResp;
import cn.caijiajia.htestconfig.service.KnowledgeBaseProductService;
import cn.caijiajia.htestconfig.service.ProductSyncStatusService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.concurrent.CompletableFuture;

/**
 * 知识库产品控制器
 */
@RestController
@RequestMapping("/kb/product")
@Slf4j
public class KnowledgeBaseProductController {

    @Resource
    private KnowledgeBaseProductService knowledgeBaseProductService;

    @Resource
    private ProductSyncStatusService productSyncStatusService;

    @GetMapping("/all")
    public CommonResp<PageInfo<KnowledgeBaseProduct>> listAll() {
        return CommonRespUtil.success("成功", knowledgeBaseProductService.listAll());
    }

    /**
     * 分页查询产品
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<KnowledgeBaseProduct>> list(@RequestBody(required = false) KnowledgeBaseProduct req,
                                                           @RequestParam(defaultValue = "1") int pageNum,
                                                           @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", knowledgeBaseProductService.queryList(req, pageNum, pageSize));
    }

    /**
     * 新增产品
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody KnowledgeBaseProduct req) {
        return CommonRespUtil.success("新增成功", knowledgeBaseProductService.save(req));
    }

    /**
     * 更新产品
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody KnowledgeBaseProduct req) {
        knowledgeBaseProductService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 产品的完整模块树
     */
    @GetMapping("/{id}")
    public CommonResp<KnowledgeBaseProductTreeResp> get(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", knowledgeBaseProductService.getById(id));
    }

    /**
     * 删除产品
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        knowledgeBaseProductService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }

    /**
     * 异步同步产品信息
     */
    @GetMapping("/async")
    public CommonResp<String> asyncProduct() {
        try {
            CompletableFuture<String> future = knowledgeBaseProductService.asyncProduct();
            log.info("异步同步任务已启动");
            return CommonRespUtil.success("异步同步任务已启动，请稍后查看日志");
        } catch (Exception e) {
            log.error("启动异步同步任务失败", e);
            return CommonRespUtil.error("启动同步任务失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取同步状态
     */
    @GetMapping("/sync/status")
    public CommonResp<SyncStatusVo> getSyncStatus() {
        SyncStatusVo status = productSyncStatusService.getCurrentStatus();
        return CommonRespUtil.success("获取同步状态成功", status);
    }
}


