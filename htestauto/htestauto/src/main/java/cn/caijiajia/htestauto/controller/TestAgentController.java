package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.domain.TestAgent;
import cn.caijiajia.htestauto.service.TestAgentService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/9/5 14:18
 */
@RestController
@RequestMapping("/agent")
public class TestAgentController {

    @Autowired
    private TestAgentService testAgentService;


    @GetMapping("/list/all")
    public CommonResp<List<TestAgent>> listAll() {
        return CommonRespUtils.success(testAgentService.listAll());
    }

    @GetMapping("/list/debug")
    public CommonResp<List<TestAgent>> listAllDebug() {
        return CommonRespUtils.success(testAgentService.listAllDebug());
    }

}
