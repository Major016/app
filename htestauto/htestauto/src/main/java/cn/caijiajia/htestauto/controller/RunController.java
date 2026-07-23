package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.DebugCaseReq;
import cn.caijiajia.htestauto.common.req.RunCaseReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestauto.service.RunService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@RestController
public class RunController {

    @Resource
    private RunService runService;

    /** 调试指定用例，任务ID设置为特殊值=0 */
    @PostMapping("/debug")
    public CommonResp<TriggerRunDTO> debugCase(@RequestBody DebugCaseReq debugCaseReq) {
        TriggerRunDTO triggerRun = runService.debugTaskCase(debugCaseReq);
        return CommonRespUtils.success(triggerRun);
    }

    /** 任务中执行用例 */
    @PostMapping("/run")
    public CommonResp<String> runCase(@RequestBody RunCaseReq runCaseReq) {
        runService.runTaskCase(runCaseReq);
        return CommonRespUtils.success();
    }


}
