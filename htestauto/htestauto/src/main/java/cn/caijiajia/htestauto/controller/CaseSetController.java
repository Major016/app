package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.CaseSetInfoVO;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.CaseSetDetailCaseInfoDo;
import cn.caijiajia.htestauto.domain.CaseSetInfo;
import cn.caijiajia.htestauto.domain.CaseSetRun;
import cn.caijiajia.htestauto.dto.enums.EntityTypeEnum;
import cn.caijiajia.htestauto.service.CaseSetDetailService;
import cn.caijiajia.htestauto.service.CaseSetInfoService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@RestController
@RequestMapping("/conf/caseSet")
public class CaseSetController {

    @Resource
    private CaseSetInfoService caseSetInfoService;

    @Resource
    private CaseSetDetailService caseSetDetailService;

    @PostMapping("/add")
    public CommonResp<Long> addCaseSet(@RequestBody AddCaseSetReq req) {
        return CommonRespUtils.success(caseSetInfoService.addCaseSet(req));
    }

    @PostMapping("/edit")
    public CommonResp<String> editCaseSet(@RequestBody AddCaseSetReq req) {
        caseSetInfoService.updateCaseSet(req);
        return CommonRespUtils.success();
    }

    /** 分页查询执行集列表 */
    @PostMapping("/list")
    public CommonResp<PageInfo<CaseSetInfo>> queryCaseSetList(@RequestBody QueryCaseSetReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        return CommonRespUtils.success(CommonRespUtils.buildPageResult(caseSetInfoService.queryList(req)));
    }

    /**
     * 查询全部执行集
     */
    @GetMapping("/list/all")
    public CommonResp<List<CaseSetInfo>> getCaseSetListAll() {
        return CommonRespUtils.success(caseSetInfoService.getListAll());
    }

    /** 分页查询执行记录列表 */
    @PostMapping("/run/list")
    public CommonResp<PageInfo<CaseSetRun>> queryCaseSetRunList(@RequestBody QueryCaseSetRunReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        return CommonRespUtils.success(CommonRespUtils.buildPageResult(caseSetInfoService.queryCaseSetRunList(req)));
    }

    /** 获取执行集基本信息 */
    @GetMapping("/{id}")
    public CommonResp<CaseSetInfoVO> getCaseSetInfo(@PathVariable Long id) {
        return CommonRespUtils.success(caseSetInfoService.getById(id));
    }

    /** 删除执行集，逻辑删除 */
    @DeleteMapping("/{id}")
    public CommonResp<String> deleteCaseSet(@PathVariable Long id) {
        caseSetInfoService.deleteCaseSet(id);
        return CommonRespUtils.success();
    }

    /** 执行集中添加用例 */
    @PostMapping("/case/add/{caseSetId}")
    public CommonResp<String> attachCase(@PathVariable Long caseSetId, @RequestBody List<Long> caseIds) {
        caseSetDetailService.attachCase(caseSetId, caseIds);
        return CommonRespUtils.success();
    }

    /** 执行集中删除用例 */
    @PostMapping("/case/delete/{caseSetId}")
    public CommonResp<String> unAttachCase(@PathVariable Long caseSetId, @RequestBody List<Long> caseIds) {
        caseSetDetailService.unAttachCase(caseSetId, caseIds);
        return CommonRespUtils.success();
    }

    @PostMapping("/case/batch/switch")
    public CommonResp<String> batchEditCaseSwitch(@RequestBody List<Long> caseRelationIds) {
        caseSetDetailService.batchEditCaseSwitch(caseRelationIds);
        return CommonRespUtils.success();
    }

    /** 获取执行下的用例列表 */
    @PostMapping("/case/list/{caseSetId}")
    public CommonResp<PageInfo<CaseSetDetailCaseInfoDo>> getSetCaseList(@PathVariable Long caseSetId, @RequestBody QueryTaskCaseReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<CaseSetDetailCaseInfoDo> result = caseSetDetailService.querySetCaseList(caseSetId, req);
        return CommonRespUtils.success(CommonRespUtils.buildPageResult(result));
    }

    @GetMapping("/case/edit/{caseSetDetailId}")
    public CommonResp<String> editCaseSetDetailCaseEnable(@PathVariable Long caseSetDetailId) {
        caseSetDetailService.editCaseSetDetailCaseEnable(caseSetDetailId);
        return CommonRespUtils.success();
    }

    /** 流水线触发CICD执行集 */
    @PostMapping("/run/ci")
    public CommonResp<String> runFromCICD(@RequestBody RunFromCICDReq req) {
        caseSetInfoService.runCICDTask(req);
        return CommonRespUtils.success();
    }

    @GetMapping("/run/result/{runId}")
    public CommonResp<String> getRunResult(@PathVariable String runId) {
        return CommonRespUtils.success(caseSetInfoService.getRunResult(runId));
    }

    /** 执行集-手动触发 */
    @PostMapping("/run/manual/{caseSetId}")
    public CommonResp<String> runFromManual(@PathVariable Long caseSetId) {
        caseSetInfoService.runManualTask(caseSetId);
        return CommonRespUtils.success();
    }

    @GetMapping("/run/test")
    public CommonResp<String> getRunTest() {
        caseSetInfoService.batchProcessCaseSetRunResults(null);
        return CommonRespUtils.success();
    }

    @PostMapping("/other/turnoff/{taskId}")
    public CommonResp<String> turnOffCaseSetRun(@PathVariable Long taskId) {
        caseSetInfoService.turnOffCaseSetRun(taskId, EntityTypeEnum.API.getName());
        return CommonRespUtils.success();
    }

    /** 根据“应用名+制品版本”查询执行集列表 */
    @PostMapping("/run/list/all")
    public List<CaseSetRun> queryCaseSetList(@RequestBody QueryCaseSetRunReq req) {
        return caseSetInfoService.queryCaseSetRunListByApp(req);
    }

    /**
     * 更新执行集执行结果
     * @param caseSetRun
     */
    @PostMapping("/run/result/edit")
    public void editRunResult(@RequestBody CaseSetRun caseSetRun) {
        caseSetInfoService.updateCaseSetRun(caseSetRun);
    }

}
