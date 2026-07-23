package cn.caijiajia.htestconfig.controller;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.TaskExecutionLog;
import cn.caijiajia.htestconfig.domain.TaskManagement;
import cn.caijiajia.htestconfig.service.HTestAiService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


@Slf4j
@RestController("/htestai")
public class HTestAiController {

    @Resource
    private HTestAiService hTestAiService;


    @PostMapping("/update/task")
    public CommonResp<String> updateTaskManagement(@RequestBody TaskManagement req) {
        hTestAiService.updateTaskManagement(req);
        return CommonRespUtil.getSuccess("更新成功");
    }

    @PostMapping("/update/task/run/log")
    public CommonResp<String> updateTaskManagementRunLog(@RequestBody TaskExecutionLog req) {
        hTestAiService.updateTaskManagementRunLog(req);
        return CommonRespUtil.getSuccess("更新成功");
    }

}
