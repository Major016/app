package cn.caijiajia.htestengine.controller;

import cn.caijiajia.htestauto.common.req.web.AccountMacReq;
import cn.caijiajia.htestauto.common.resp.AccountInfoResp;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestengine.common.req.MockSceneSwitchReq;
import cn.caijiajia.htestengine.common.req.WebCaseOutputToResult;
import cn.caijiajia.htestengine.common.req.WebCaseRunLogResult;
import cn.caijiajia.htestengine.common.req.runWebCaseReq;
import cn.caijiajia.htestengine.common.resp.ApplicationWhiteListResp;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.constant.RunConstant;
import cn.caijiajia.htestengine.domain.TestAgent;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.service.TestAgentService;
import cn.caijiajia.htestengine.service.TestWebService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import java.util.List;
import java.util.Map;

import static cn.caijiajia.htestengine.constant.RunConstant.CASE_PASS_REDIS_KEY_FORMAT;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/12 14:24
 */

@RestController
@Slf4j
@RequestMapping("/web")
public class TestWebController {

    @Resource
    private TestWebService testWebService;

    @Resource
    private TestAgentService testAgentService;

    @Resource
    protected RedisUtils redisUtils;


    /** 执行用例 */
    @PostMapping("/run/case")
    public void executeWebCase(@RequestBody runWebCaseReq req) {
        log.info("接收到WEB自动化用例: {}", JSON.toJSONString(req));
        testWebService.executeWebCase(req);
    }

    @PostMapping("/result/save")
    public void saveWebResult(@RequestBody runWebCaseReq req) {
        log.info("接收WEB自动化执行结果: {}", JSON.toJSONString(req));
        testWebService.saveWebResult(req);
    }
    @PostMapping("/run_log")
    public void saveRunLogResult(@RequestParam(value = "runLogId") String runLogId,
                                 @RequestParam(value = "stepId", required = false) String stepId,
                                 @RequestParam(value = "runResult", required = false) String runResult,
                                 @RequestParam(value = "runRemark", required = false) String runRemark,
                                 @RequestBody(required = false) byte[] fileBytes) {
        WebCaseRunLogResult result = new WebCaseRunLogResult();
        if (StringUtils.isNotEmpty(runResult)) {
            result.setRunResult(runResult);
        }
        if (StringUtils.isNotEmpty(runRemark)) {
            result.setRunRemark(runRemark);
        }
        if (StringUtils.isNotEmpty(stepId)) {
            result.setStepId(Long.valueOf(stepId));
        }
        result.setRunLogId(Long.valueOf(runLogId));
        testWebService.saveRunLogResult(result, fileBytes);
    }

    @PostMapping("/output_to")
    public void saveOutputToResult(@RequestParam(value = "runLogId") String runLogId,
                                 @RequestParam(value = "stepId", required = false) String stepId,
                                 @RequestParam(value = "outputType", required = false) String outputType,
                                 @RequestParam(value = "outputName", required = false) String outputName,
                                 @RequestBody(required = false) byte[] outputBytes) {
        WebCaseOutputToResult result = new WebCaseOutputToResult();
        result.setRunLogId(Long.valueOf(runLogId));

        if (StringUtils.isNotEmpty(stepId)) {
            result.setStepId(Long.valueOf(stepId));
        }
        if (StringUtils.isNotEmpty(outputType)) {
            result.setOutputType(outputType);
        }
        if (StringUtils.isNotEmpty(outputName)) {
            result.setOutputName(outputName);
        }
        testWebService.saveOutputToResult(result, outputBytes);
    }

    @PostMapping("/set_transfer")
    public void setTransfer(@RequestParam(value = "caseId") String caseId,
                             @RequestParam(value = "transferName") String transferName,
                             @RequestBody(required = false) String transferValue) {

        if(StringUtils.isEmpty(caseId)){
            return;
        }
        if (StringUtils.isEmpty(transferName)) {
            return;
        }
        redisUtils.setCaseParamValue(String.format(RunConstant.CASE_PASS_REDIS_KEY_FORMAT, caseId,transferName),
                transferValue);
    }

    @PostMapping("/get_transfer")
    public String getTransfer(@RequestParam(value = "caseId") String caseId,
                            @RequestParam(value = "transferName") String transferName) {

        if(StringUtils.isEmpty(caseId)){
            return null;
        }
        if (StringUtils.isEmpty(transferName)) {
            return null;
        }
        String redisKey = String.format(CASE_PASS_REDIS_KEY_FORMAT, caseId, transferName);
        if (Boolean.TRUE.equals(redisUtils.hasKey(redisKey))) {
            return redisUtils.getKeyValue(redisKey);
        }
        log.error("没有找到传值计算结果,用例={},传值名={}", caseId,transferName);
        throw new HTestEngineException("计算传值出错，传值名: " + transferName);
    }

    @PostMapping("/get_user_login_info")
    public AccountInfoResp getUserLoginInfo(@RequestParam(value = "userName") String account,
                                          @RequestParam(value = "userMac") String macAddr) {
        return testWebService.getUserLoginInfo(account, macAddr);
    }

    /**
     * 添加agent
     */
    @PostMapping("/agent/add")
    public void add(@RequestBody TestAgent testAgent) {
        testAgentService.add(testAgent);
    }

    /**
     * 删除agent
     */
    @PostMapping("/agent/delete")
    public void delete(@RequestParam Long id) {
        testAgentService.delete(id);
    }

    /**
     * 更新agent
     */
    @PutMapping("/agent/update")
    public void update(@RequestBody TestAgent testAgent) {
        testAgentService.update(testAgent);
    }

    @PostMapping("/agent/register")
    public void register(@RequestBody TestAgent testAgent) {
        testAgentService.register(testAgent);
    }

    @PostMapping("/standard/mock/scene/switch")
    public void mockSceneSwitch(@RequestBody MockSceneSwitchReq mockSceneSwitchReq) {
        testAgentService.switchMockScene(mockSceneSwitchReq);
    }

    @GetMapping("/application/white/list/{env}")
    public Map<String, List<String>> getApplicationWhiteList(@PathVariable String env) {
        return testAgentService.getApplicationWhiteList(env);
    }

}
