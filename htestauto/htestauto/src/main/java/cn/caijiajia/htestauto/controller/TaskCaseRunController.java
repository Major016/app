package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.QueryTaskCaseRunReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.TaskCaseRunBatchEditVO;
import cn.caijiajia.htestauto.common.vo.TaskCaseRunVO;
import cn.caijiajia.htestauto.service.TaskCaseRunService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/2/27
 */
@Slf4j
@RestController
@RequestMapping("/task/case/run")
public class TaskCaseRunController {

    @Resource
    private TaskCaseRunService taskCaseRunService;

    /** 查询任务中用例最新执行记录 */
    @PostMapping("/latest")
    public CommonResp<PageInfo<TaskCaseRunVO>> getTaskCaseRun(@RequestBody QueryTaskCaseRunReq req) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        PageInfo<TaskCaseRunVO> result = taskCaseRunService.queryTaskCaseRun(req);
        stopWatch.stop();
        log.info("查询任务中用例最新执行记录,cost: {}ms", stopWatch.getLastTaskTimeMillis());
        return CommonRespUtils.success(result);
    }

    @PostMapping("/edit")
    public CommonResp<String> editTaskCaseRunFailResult(@RequestBody TaskCaseRunBatchEditVO req) {
        taskCaseRunService.editTaskCaseRunFailResult(req);
        return CommonRespUtils.success();
    }
}
