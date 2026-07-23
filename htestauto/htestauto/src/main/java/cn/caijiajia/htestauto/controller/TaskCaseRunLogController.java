package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.CaseLogListVO;
import cn.caijiajia.htestauto.common.vo.CaseRunStepVO;
import cn.caijiajia.htestauto.common.vo.RunLogInfoVO;
import cn.caijiajia.htestauto.service.CaseRunStepService;
import cn.caijiajia.htestauto.service.TaskCaseRunLogService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@RestController
@RequestMapping("/task/case/run")
public class TaskCaseRunLogController {

    @Resource
    private TaskCaseRunLogService taskCaseRunLogService;

    @Resource
    private CaseRunStepService caseRunStepService;

    /** 查询任务中指定用例的执行记录
     * @param taskId 任务ID
     * @param caseId 用例ID
     * @param parentLogId 父级logId，当该参数不为空，说明查看的是指定流程用例执行记录
     * */
    @GetMapping("/{taskId}/{caseId}")
    public CommonResp<CaseLogListVO> getTaskCaseRunCount(@PathVariable Long taskId, @PathVariable Long caseId,
                                                        @RequestParam(required = false) Long parentLogId) {
        return CommonRespUtils.success(taskCaseRunLogService.getTaskCaseRunLog(taskId, caseId, parentLogId));
    }

    /**
     * 查询某个单用例或者流程用例的执行记录
     */
    @GetMapping("/get/debug")
    public CommonResp<CaseLogListVO> getDebugCaseRunCount(@RequestParam Long runLogId, @RequestParam Integer caseType,
                                                          @RequestParam(required = false) Long subCaseId) {
        return CommonRespUtils.success(taskCaseRunLogService.getDebugCaseRunLog(runLogId, caseType, subCaseId));
    }

    /** 查询指定执行记录基本信息 */
    @GetMapping("/log/{runLogId}")
    public CommonResp<RunLogInfoVO> getRunLogDetail(@PathVariable Long runLogId) {
        return CommonRespUtils.success(taskCaseRunLogService.getRunLogInfo(runLogId));
    }

    /** 查询指定执行记录，执行步骤信息 */
    @GetMapping("/log/step/{runLogId}")
    public CommonResp<List<CaseRunStepVO>> getRunLogStep(@PathVariable Long runLogId) {
        return CommonRespUtils.success(caseRunStepService.getByRunLogId(runLogId));
    }

}
