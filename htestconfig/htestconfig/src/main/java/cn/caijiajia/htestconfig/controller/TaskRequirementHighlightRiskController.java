package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.TaskRequirementHighlightRiskQueryReq;
import cn.caijiajia.htestconfig.common.req.TaskRequirementHighlightRiskReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.TaskRequirementHighlightRisk;
import cn.caijiajia.htestconfig.service.TaskRequirementHighlightRiskService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 需求亮点与风险控制器
 */
@RestController
@RequestMapping("/task/requirement/highlight-risk")
@Slf4j
public class TaskRequirementHighlightRiskController {

    @Resource
    private TaskRequirementHighlightRiskService taskRequirementHighlightRiskService;

    /**
     * 分页查询亮点与风险
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<TaskRequirementHighlightRisk>> list(@RequestBody(required = false) TaskRequirementHighlightRiskQueryReq req) {
        return CommonRespUtil.success("成功", taskRequirementHighlightRiskService.queryList(req));
    }

    /**
     * 根据需求分析ID查询所有亮点与风险
     */
    @GetMapping("/analysis/{analysisId}")
    public CommonResp<List<TaskRequirementHighlightRisk>> listByAnalysisId(@PathVariable Long analysisId) {
        return CommonRespUtil.success("查询成功", taskRequirementHighlightRiskService.listByAnalysisId(analysisId));
    }

    /**
     * 根据需求分析ID和类型查询
     */
    @GetMapping("/analysis/{analysisId}/type/{type}")
    public CommonResp<List<TaskRequirementHighlightRisk>> listByAnalysisIdAndType(@PathVariable Long analysisId, @PathVariable Integer type) {
        return CommonRespUtil.success("查询成功", taskRequirementHighlightRiskService.listByAnalysisIdAndType(analysisId, type));
    }

    /**
     * 根据ID查询亮点与风险
     */
    @GetMapping("/{id}")
    public CommonResp<TaskRequirementHighlightRisk> get(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", taskRequirementHighlightRiskService.getById(id));
    }

    /**
     * 新增亮点与风险
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody TaskRequirementHighlightRiskReq req) {
        return CommonRespUtil.getSuccess(taskRequirementHighlightRiskService.save(req));
    }

    /**
     * 更新亮点与风险
     */
    @PutMapping("/update")
    public CommonResp<String> update(@RequestBody TaskRequirementHighlightRiskReq req) {
        taskRequirementHighlightRiskService.update(req);
        return CommonRespUtil.getSuccess("更新成功");
    }

    /**
     * 删除亮点与风险
     */
    @PostMapping("/delete")
    public CommonResp<String> delete(@RequestBody TaskRequirementHighlightRiskReq req) {
        taskRequirementHighlightRiskService.deleteById(req);
        return CommonRespUtil.getSuccess("删除成功");
    }
}

