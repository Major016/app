package cn.caijiajia.htestengine.controller;

import cn.caijiajia.htestauto.common.req.AddConfVariableReq;
import cn.caijiajia.htestauto.dto.ActionRunLogContent;
import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import cn.caijiajia.htestengine.common.resp.CommonResp;
import cn.caijiajia.htestengine.common.vo.TestMapVO;
import cn.caijiajia.htestengine.common.vo.TestObjectVO;
import cn.caijiajia.htestengine.common.vo.TestObjectVO2;
import cn.caijiajia.htestengine.core.ExecuteService;
import cn.caijiajia.htestengine.core.handle.AbstractHandle;
import cn.caijiajia.htestengine.core.handle.HandleFactory;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import cn.caijiajia.htestengine.dto.CoverageCollectHandleResult;
import cn.caijiajia.htestengine.dto.execute.ExecuteLastMetaDTO;
import cn.caijiajia.htestengine.service.OssStorageService;
import cn.caijiajia.htestengine.service.RunLogDetailService;
import cn.caijiajia.htestengine.service.TestAgentService;
import cn.caijiajia.htestengine.service.TestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/31
 */
@RestController
@RequestMapping("/test")
@Slf4j
public class TestController {

    @Resource
    private OssStorageService ossStorageService;

    @Resource
    private RunLogDetailService runLogDetailService;

    @Resource
    private ExecuteService executeService;

    @Resource
    private TestService testService;

    @Resource
    private TestAgentService testAgentService;

    @GetMapping("/oss/download")
    public String downloadOssFile(@RequestParam String filepath) {
        return ossStorageService.getDownloadUrl(filepath);
    }

    @PostMapping("/oss/batchInsert")
    public String batchInsert() {
        RunLogDetail runLogDetail=new RunLogDetail();
        runLogDetail.setRunLogId(11L);
        runLogDetail.setRunStatus(1);
        ActionRunLogContent actionRunLogContent=new ActionRunLogContent();
        actionRunLogContent.setName("testOssObj");
        actionRunLogContent.setDatasourceId(1L);
        actionRunLogContent.setDatasourceName("test");
        List<ActionRunLogContent> list=new ArrayList<>();
        list.add(actionRunLogContent);
        runLogDetailService.batchSaveContentToOss(runLogDetail,list);
        return "success";
    }
    /** 执行用例 */
    @PostMapping("/run/case")
    public void executeCase(@RequestParam Long flowCaseId, @RequestParam  Long caseId, @RequestBody  TriggerRunDTO runDTO) {
        executeService.runMetaCaseCoreTest(flowCaseId,caseId,runDTO);
    }

    @GetMapping("/send/ding/talk")
    public void sendDingTalk() throws IOException {
        testAgentService.checkAgentHeartbeat();
    }


    @Resource
    private HandleFactory handleFactory;
    @PostMapping("/test/coverage/collect")
    public CommonResp testCoverageCollect(@RequestBody ExecuteLastMetaDTO test,@RequestParam Long flowCaseId){

        //8.AI生成的有效用例收集覆盖率
//        ExecuteLastMetaDTO executeLastMetaDTO = new ExecuteLastMetaDTO();
//        executeLastMetaDTO.setFuzzingId("5");
//        executeLastMetaDTO.setCaseId(1722L);
//        executeLastMetaDTO.setGenerateId(1722L);
//        executeLastMetaDTO.setTaskId(6433L);
//        executeLastMetaDTO.setRunLogId(53754L);
        log.info("executeLastMetaDTO={}", test);
        AbstractHandle<ExecuteLastMetaDTO, CoverageCollectHandleResult> coverageCollectHandle = handleFactory.getByType(RunStepEnum.COVERAGE_COLLECT);
        coverageCollectHandle.handle(flowCaseId, test.getCaseId(), test);
        CoverageCollectHandleResult coverageCollectHandleResult = coverageCollectHandle.getResult();
        return CommonResp.builder().code(200).message("success").data(coverageCollectHandleResult).build();
    }

    /**
     * 测试接口
     * @param testObjectVO
     * @return
     */
    @PostMapping("/my/first")
    public CommonResp test01(@RequestBody TestObjectVO testObjectVO) {
        return testService.test();
    }

    /**
     * 测试接口
     * @param testMapVO
     * @return
     */
    @PostMapping("/my/second")
    public CommonResp test02(@RequestBody TestMapVO testMapVO) {
        return testService.test02();
    }

    @PostMapping("/my/ten")
    public CommonResp test10(@RequestBody TestObjectVO2 testObjectVO2) {
        return testService.test03(testObjectVO2);
    }

    @PostMapping("/my/third")
    public CommonResp test03(@RequestBody TestMapVO testMapVO) {
        return testService.test02();
    }

    @GetMapping(value = "/get/mock/{id}")
    public Object getMock(@PathVariable Long id,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) Long age){
        return testService.getMock(id, name, age);
    }

    @PostMapping(value = "/post/mock/{id}")
    public Object postMock(@PathVariable Long id,
                           @RequestParam(required = false) String name,
                           @RequestParam(required = false) Long age,
                           @RequestBody AddConfVariableReq req){
        return testService.postMock(id, name, age, req);
    }

    @PutMapping(value = "/put/mock/{id}/{appName}")
    public Object putMock(@PathVariable Long id,
                          @PathVariable String appName,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) Long age,
                          @RequestBody AddConfVariableReq req){
        return testService.putMock(id, appName, name, age, req);
    }

    @DeleteMapping(value = "/del/mock/{id}/{appName}")
    public Object delMock(@PathVariable Long id,
                          @PathVariable String appName,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) Long age){
        return testService.delMock(id, appName, name, age);
    }
}
