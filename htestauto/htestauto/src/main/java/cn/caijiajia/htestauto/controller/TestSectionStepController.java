package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.appdto.ColumnInfoDTO;
import cn.caijiajia.htestauto.common.req.ParseSqlReq;
import cn.caijiajia.htestauto.common.req.web.AddSectionStepReq;
import cn.caijiajia.htestauto.common.req.web.CopyStepReq;
import cn.caijiajia.htestauto.common.req.web.EditEntityStepFieldReq;
import cn.caijiajia.htestauto.common.req.web.EditSectionStepReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.ParseSqlResultVO;
import cn.caijiajia.htestauto.common.vo.web.ConfFieldVO;
import cn.caijiajia.htestauto.domain.TestSectionStep;
import cn.caijiajia.htestauto.common.vo.web.SectionStepContentVO;
import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.service.TestSectionStepService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.SqlParseUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 18:42
 **/
@RestController
@RequestMapping("/section/step")
public class TestSectionStepController {
    @Autowired
    private TestSectionStepService testSectionStepService;

    /** 获取模板步骤信息 */
    @GetMapping("/get/{id}")
    public CommonResp<TestSectionStep> getTestSectionStep(@PathVariable Long id) {
        return CommonRespUtils.success(testSectionStepService.getSectionStepById(id));
    }

    /** 更新模板步骤信息 */
    @PutMapping("/update/{id}")
    public CommonResp<String> updateSectionStep(@PathVariable Long id, @RequestBody EditSectionStepReq req) {

        //return testSectionStepService.update(id, req);
        return testSectionStepService.switchStepField(id, req);
    }

    /** 获取模板步骤携带参数 */
    @GetMapping("/get/content/{id}")
    public CommonResp<SectionStepContentVO> getStepContent(@PathVariable Long id) {
        return CommonRespUtils.success(testSectionStepService.getStepContent(id));
    }
    @GetMapping("/del/{id}")
    public CommonResp<Long> delete(@PathVariable Long id) {
        return CommonRespUtils.success(testSectionStepService.delete(id));
    }

    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody AddSectionStepReq req) {
        return CommonRespUtils.success(testSectionStepService.addTestSectionStep(req));
    }

    @PostMapping("/copy")
    public CommonResp<Long> copyStep(@RequestBody CopyStepReq req) {
        return CommonRespUtils.success(testSectionStepService.copyStep(req));
    }

    @PostMapping("/parse/code")
    public CommonResp<List<ConfFieldVO>> parseCode(@RequestBody EditEntityStepFieldReq req) {
        return CommonRespUtils.success(testSectionStepService.parseCode(req));
    }
}
