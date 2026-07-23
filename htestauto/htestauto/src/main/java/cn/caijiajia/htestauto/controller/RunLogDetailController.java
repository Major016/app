package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.detail.QueryCaseActionLogDetailReq;
import cn.caijiajia.htestauto.common.req.detail.QueryLogDetailPageBase;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.StepPicAndMessageVO;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.domain.RunLogDetail;
import cn.caijiajia.htestauto.domain.TestEntity;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.common.vo.CaseDetailVO;
import cn.caijiajia.htestauto.common.vo.detail.CaseAssertLogDetailVO;
import cn.caijiajia.htestauto.dto.*;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.enums.CaseActionType;
import cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum;
import cn.caijiajia.htestauto.service.*;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author chenxiao
 * @date 2024/4/11
 */
@RestController
public class RunLogDetailController {

    @Resource
    private RunLogDetailService runLogDetailService;

    /** 查询执行详情，接口基本信息
     * */
    @ApiOperation("查询执行详情-接口基本信息")
    @GetMapping("/log/detail/api/{runLogId}")
    public CommonResp<ApiDefinition>getRunLogDetailApiInfo(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.API_INFO)) {
            return CommonRespUtils.success(new ApiDefinition());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.API_INFO.getCode(), null);
        List<ApiDefinition> apiInfoList = JSON.parseArray(content, ApiDefinition.class);
        if(CollectionUtils.isEmpty(apiInfoList)){
            return CommonRespUtils.success(new ApiDefinition());
        }
        return CommonRespUtils.success(apiInfoList.get(0));
    }

    /** 查询执行详情，接口中请求参数
     * */
    @ApiOperation("查询执行详情-接口中请求参数")
    @GetMapping("/log/detail/api/req/{runLogId}")
    public CommonResp<List<CaseDataVO>> getRunLogDetailApiReqParam(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.API_INFO)) {
            return CommonRespUtils.success(Collections.emptyList());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.API_INFO.getCode(), null);
        List<ApiDefinition> apiInfoList = JSON.parseArray(content, ApiDefinition.class);
        if(CollectionUtils.isEmpty(apiInfoList)){
            return CommonRespUtils.success(Collections.emptyList());
        }
        ApiDefinition apiDefinition = apiInfoList.get(0);
        return CommonRespUtils.success(apiDefinition.getRequest().getChildren());
    }

    /** 查询执行详情，接口中应答参数
     * */
    @ApiOperation("查询执行详情-接口中应答参数")
    @GetMapping("/log/detail/api/resp/{runLogId}")
    public CommonResp<List<CaseDataVO>> getRunLogDetailApiRespParam(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.API_INFO)) {
            return CommonRespUtils.success(Collections.emptyList());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.API_INFO.getCode(), null);
        List<ApiDefinition> apiInfoList = JSON.parseArray(content, ApiDefinition.class);
        if (CollectionUtils.isEmpty(apiInfoList)) {
            return CommonRespUtils.success(Collections.emptyList());
        }
        ApiDefinition apiDefinition = apiInfoList.get(0);
        return CommonRespUtils.success(apiDefinition.getResponse().get(0).getChildren());
    }

    /** 查询执行详情，接口中请求参数
     * */
    @ApiOperation("根据类型查询执行记录详情数据")
    @GetMapping("/log/detail/entry/{runLogId}")
    public CommonResp<EntryInfoWithParamDTO> getRunLogDetailEntryInfo(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.ENTRY_INFO)) {
            return CommonRespUtils.success(new EntryInfoWithParamDTO());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.ENTRY_INFO.getCode(), null);
//        return CommonRespUtils.success(JSON.parseObject(content, EntryInfoWithParamDTO.class));

        List<EntryInfoWithParamDTO> entryInfoWithParamDTOS = runLogDetailService.parseList(content, EntryInfoWithParamDTO.class);
        if(CollectionUtils.isEmpty(entryInfoWithParamDTOS)){
            return CommonRespUtils.success(new EntryInfoWithParamDTO());
        }
        return CommonRespUtils.success(entryInfoWithParamDTOS.get(0));
    }

    /** 查询执行详情用例基本信息
     * */
    @ApiOperation("查询执行详情用例基本信息")
    @GetMapping("/log/detail/case/{runLogId}")
    public CommonResp<CaseDetailVO> getRunLogDetailCaseInfo(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.CASE_INFO)) {
            return CommonRespUtils.success(new CaseDetailVO());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.CASE_INFO.getCode(), null);
//        return CommonRespUtils.success(JSON.parseObject(content, CaseDetailVO.class));
        List<CaseDetailVO> caseDetailVOList = runLogDetailService.parseList(content, CaseDetailVO.class);
        if(CollectionUtils.isEmpty(caseDetailVOList)){
            return CommonRespUtils.success(new CaseDetailVO());
        }
        return CommonRespUtils.success(caseDetailVOList.get(0));
    }

    /** 查询执行详情实际请求参数
     * */
    @ApiOperation("查询执行详情实际请求参数")
    @GetMapping("/log/detail/req/{runLogId}")
    public CommonResp<List<CaseDataWithActualVO>> getRunLogDetailActualReqParam(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.REQ_PARAM)) {
            return CommonRespUtils.success(Collections.emptyList());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.REQ_PARAM.getCode(), null);
        return CommonRespUtils.success(JSON.parseArray(content, CaseDataWithActualVO.class));
    }

    /** 查询执行详情-请求报文
     * */
    @ApiOperation("查询执行详情-请求报文")
    @GetMapping("/log/detail/req/byte/{runLogId}")
    public CommonResp<JSONObject> getRunLogDetailActualReqByte(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.REQ_BYTE)) {
            return CommonRespUtils.success(new JSONObject());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.REQ_BYTE.getCode(), null);
        return CommonRespUtils.success(JSON.parseObject(content));
    }

    /** 查询执行详情-响应报文
     * */
    @ApiOperation("查询执行详情-响应报文")
    @GetMapping("/log/detail/resp/byte/{runLogId}")
    public CommonResp<JSONObject> getRunLogDetailActualRespByte(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.REP_BYTE)) {
            return CommonRespUtils.success(new JSONObject());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.REP_BYTE.getCode(), null);
        return CommonRespUtils.success(JSON.parseObject(content));
    }

    /** 查询执行详情-前后置动作
     * */
    @ApiOperation("查询执行详情-前后置动作")
    @PostMapping("/log/detail/action")
    public CommonResp<PageInfo<ActionRunLogContent>> getRunLogDetailPreActionList(@RequestBody QueryCaseActionLogDetailReq req) {
        Integer category = req.getCategory();
        LogDetailTypeEnum typeEnum = CaseActionType.PRE_ACTION.getCode().equals(category) ?
                LogDetailTypeEnum.PRE_ACTION : LogDetailTypeEnum.POST_ACTION;
        if (!runLogDetailService.logExists(req.getRunLogId(), typeEnum)) {
            return CommonRespUtils.success(CommonRespUtils.buildPageResult(Collections.emptyList()));
        }
        return CommonRespUtils.success(runLogDetailService.getActionList(req));
    }

    /** 查询执行详情-传值和检查点
     * */
    @ApiOperation("查询执行详情-传值和检查点")
    @PostMapping("/log/detail/assert")
    public CommonResp<PageInfo<CaseAssertLogDetailVO>> getRunLogDetailAssertList(@RequestBody QueryLogDetailPageBase req) {
        return CommonRespUtils.success(runLogDetailService.getAssertList(req));
    }

    /** 查询执行详情，模板基本信息
     *  不包含具体的步骤和片段信息
     */
    @ApiOperation("查询执行详情-模板基本信息")
    @GetMapping("/log/detail/web/{runLogId}")
    public CommonResp<TestEntity>getRunLogDetailEntityInfo(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.TMPL_BASIC_INFO)) {
            return CommonRespUtils.success(new TestEntity());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.TMPL_BASIC_INFO.getCode(), null);
        List<TestEntity> testEntities = JSON.parseArray(content, TestEntity.class);
        if(CollectionUtils.isEmpty(testEntities)){
            return CommonRespUtils.success(new TestEntity());
        }
        return CommonRespUtils.success(testEntities.get(0));
    }

    /** 查询模板内容*/
    @ApiOperation("查询模版信息-模版内容")
    @GetMapping("/log/detail/teml/content/{runLogId}")
    public CommonResp<TestEntityContentVO> getRunLogDetailTemlContent(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.TMPL_CONTENT_INFO)) {
            return CommonRespUtils.success(new TestEntityContentVO());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.TMPL_CONTENT_INFO.getCode(), null);
        List<TestEntityContentVO> testEntityContentVOS = JSON.parseArray(content, TestEntityContentVO.class);
        if(CollectionUtils.isEmpty(testEntityContentVOS)){
            return CommonRespUtils.success(new TestEntityContentVO());
        }
        return CommonRespUtils.success(testEntityContentVOS.get(0));
    }

    /**  模板参数-模版内容-带实际值-带成功失败 */
    @ApiOperation("查询模板参数-模版内容-带实际值")
    @GetMapping("/log/detail/teml/param/{runLogId}")
    public CommonResp<TestEntityContentVO> getRunLogDetailActualReqParam2(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.TMPL_PARAM_INFO)) {
            return CommonRespUtils.success(new TestEntityContentVO());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.TMPL_PARAM_INFO.getCode(), null);
        TestEntityContentVO testEntityContentVO = JSON.parseObject(content, TestEntityContentVO.class);
        //填充步骤执行成功、失败结果
        runLogDetailService.fillStepRunLog(testEntityContentVO, runLogId);
        return CommonRespUtils.success(testEntityContentVO);
    }

    /** 模板参数-模版内容-步骤的截图 */
    @ApiOperation("查询每个步骤的截图")
    @GetMapping("/log/detail/step/img/{runLogId}/{stepId}")
    public CommonResp<StepPicAndMessageVO> getRunLogDetailStepImg(@PathVariable Long runLogId, @PathVariable Long stepId) {
        RunLogDetail runLogDetail = runLogDetailService.findOneRunLogDetail(runLogId, stepId,LogDetailTypeEnum.STEP_RUN_RESULT);
        //StepPicAndMessageVO stepPicAndMessageVO =  new StepPicAndMessageVO();
        if (Objects.isNull(runLogDetail)) {
            return CommonRespUtils.success(new StepPicAndMessageVO());
        }
        //String url = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.STEP_RUN_RESULT.getCode(), stepId);
        //stepPicAndMessageVO.setPicUrl(url);
        StepPicAndMessageVO stepPicAndMessageVO = runLogDetailService.getContentAndOutputFromOss(runLogDetail);
        stepPicAndMessageVO.setResult(runLogDetail.getContent());
        return CommonRespUtils.success(stepPicAndMessageVO);
    }

    /** 模板参数-模板脚本-拼出来的脚本 */
    @ApiOperation("查询执行详情实际请求参数")
    @GetMapping("/log/detail/teml/script/{runLogId}")
    public CommonResp<String> getRunLogDetailActualReqParam3(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.TMPL_SCRIPT_INFO)) {
            return CommonRespUtils.success("");
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.TMPL_SCRIPT_INFO.getCode(), null);
        return CommonRespUtils.success(content);
    }

    /** 查询接口覆盖率数据
     * */
    @ApiOperation("查询接口覆盖率数据")
    @GetMapping("/log/detail/coverage/{runLogId}")
    public CommonResp<JSONObject> getRunLogDetailCoverageData(@PathVariable Long runLogId) {
        if (!runLogDetailService.logExists(runLogId, LogDetailTypeEnum.API_COVERAGE_DATA)) {
            return CommonRespUtils.success(new JSONObject());
        }
        String content = runLogDetailService.getContentFromOss(runLogId, LogDetailTypeEnum.API_COVERAGE_DATA.getCode(), null);
        return CommonRespUtils.success(JSON.parseObject(content));
    }

}
