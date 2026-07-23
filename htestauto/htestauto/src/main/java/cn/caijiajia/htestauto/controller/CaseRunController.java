package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@RestController
@RequestMapping("/case/execute")
public class CaseRunController {

    /** 查询任务下的用例最新的执行结果 */
    @GetMapping("/{taskId}")
    public CommonResp<String> getTaskLatestRunLog(@PathVariable Long taskId) {
        return CommonRespUtils.success();
    }
}
