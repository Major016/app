package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.TaskRequirementAnalysisQueryReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.common.resp.TaskRequirementAnalysisDetailResp;
import cn.caijiajia.htestconfig.domain.TaskRequirementAnalysis;
import cn.caijiajia.htestconfig.service.TaskRequirementAnalysisService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 需求分析控制器
 */
@RestController
@RequestMapping("/task/requirement/analysis")
@Slf4j
public class TaskRequirementAnalysisController {

    @Resource
    private TaskRequirementAnalysisService taskRequirementAnalysisService;


    @GetMapping("/detail/{taskId}")
    public CommonResp<TaskRequirementAnalysisDetailResp> getTaskRequirementAnalysisDetail(@PathVariable("taskId") Long taskId) {
        return CommonRespUtil.getSuccess(taskRequirementAnalysisService.getTaskRequirementAnalysisDetail(taskId));
    }

    /**
     * 分页查询需求分析
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<TaskRequirementAnalysis>> list(@RequestBody(required = false) TaskRequirementAnalysisQueryReq req) {
        return CommonRespUtil.success("成功", taskRequirementAnalysisService.queryList(req));
    }

    /**
     * 根据ID查询需求分析
     */
    @GetMapping("/{id}")
    public CommonResp<TaskRequirementAnalysis> get(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", taskRequirementAnalysisService.getById(id));
    }

    /**
     * 根据任务ID查询需求分析
     */
    @GetMapping("/task/{taskId}")
    public CommonResp<TaskRequirementAnalysis> getByTaskId(@PathVariable Long taskId) {
        return CommonRespUtil.success("查询成功", taskRequirementAnalysisService.getByTaskId(taskId));
    }

    /**
     * 新增需求分析
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody TaskRequirementAnalysis req) {
        return CommonRespUtil.success("新增成功", taskRequirementAnalysisService.save(req));
    }

    /**
     * 更新需求分析
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody TaskRequirementAnalysis req) {
        taskRequirementAnalysisService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 删除需求分析
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        taskRequirementAnalysisService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}

