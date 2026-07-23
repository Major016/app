package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.resp.CaseInfoResp;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.service.CaseApiDataService;
import cn.caijiajia.htestauto.service.CaseDataService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/18
 */
@RestController
@Api(value = "用例参数数据相关")
public class CaseDataController {

    @Resource
    private CaseDataService caseDataService;

    @Resource
    private CaseApiDataService caseApiDataService;

    /** 获取用例数据，通过api差异对比接口 */
    @GetMapping("/case/data/{id}")
    @ApiOperation("获取用例接口请求参数-带差异信息")
    public CommonResp<List<CaseDataVO>> getCaseData(@PathVariable Long id,
                                                   @RequestParam(required = false, defaultValue = "SIT") String env) {
        return CommonRespUtils.success(caseApiDataService.getApiCaseDataV1(id, env));
    }

    /** 获取当前用例关联的接口，请求参数。通过api详情接口 */
    @GetMapping("/case/data/req/{id}")
    @ApiOperation("获取用例接口请求参数")
    public CommonResp<List<CaseDataVO>> getCaseApiReqParam(@PathVariable Long id,
                                               @RequestParam(required = false, defaultValue = "SIT") String env) {
        return CommonRespUtils.success(caseApiDataService.getApiCaseDataV1(id, env));
    }

    /** 获取当前用例关联的接口，response参数 */
    @ApiOperation("获取当前用例关联的接口response参数")
    @GetMapping("/case/data/resp/{id}")
    public CommonResp<List<CaseDataVO>> getCaseApiRespParam(@PathVariable Long id) {
        return CommonRespUtils.success(caseApiDataService.getApiRespData(id));
    }

    /** 设置参数值 */
    @ApiOperation("设置接口请求参数值")
    @PostMapping("/case/data/set")
    public CommonResp<String> setParamKeyValue(@RequestBody SetParamValueReq req) {
        caseDataService.setApiParamValue(req);
        return CommonRespUtils.success();
    }

    /** 设置参数值-批量操作。例如：清空参数值、设置为null */
    @PostMapping("/case/data/set/v2")
    public CommonResp<String> setParamKeyValue(@RequestBody SetParamValueV2Req req) {
        caseDataService.setApiParamValueV2(req);
        return CommonRespUtils.success();
    }

    /** 恢复参数为默认值。若默认值为null，则删除数据 */
    @PostMapping("/case/data/default")
    public CommonResp<String> setParamDefaultValue(@RequestBody SetParamDefaultReq req) {
        caseDataService.recoverParamDefaultValue(req);
        return CommonRespUtils.success();
    }

    /** 增删改req_body里面的items */
    @PostMapping("/case/data/items/set")
    public CommonResp<String> setItemsValue(@RequestBody SetItemsReq req) {
        caseDataService.setItemsValue(req);
        return CommonRespUtils.success();
    }

    /**
     * 请求参数，Json数据导入
     */
    @PostMapping("/case/data/import")
    public CommonResp<String> importData(@RequestBody ImportDataReq req) {
        caseDataService.importData(req);
        return CommonRespUtils.success();
    }

    /**
     * 获取当前用户,当前参数的全部相关用例
     * 暂不支持批量维护能为item
     */
    @PostMapping("/related/case/obtain")
    public CommonResp<List<CaseInfoResp>> obtainRelatedCase(@RequestBody BatchQueryCaseDataReq batchEditCaseDataReq){
        return CommonRespUtils.success(caseDataService.obtainRelatedCase(batchEditCaseDataReq));
    }

    @PostMapping("/case/data/batch/edit")
    public CommonResp<String> batchEditCaseData(@RequestBody List<CaseInfoResp> req){
        caseDataService.batchEditCaseData(req);
        return CommonRespUtils.success();
    }

    /**
     * 全量粘贴-暂不用
     */
    @PostMapping("/case/data/batch/paste")
    public CommonResp<String> batchPasteCaseData(@RequestBody BatchEditCaseDataReq req){
        caseDataService.batchPasteCaseData(req);
        return CommonRespUtils.success();
    }

    /**
     * 全量清空-暂不用
     */
    @PostMapping("/case/data/batch/clear")
    public CommonResp<String> batchClearCaseData(@RequestBody BatchEditCaseDataReq req){
        caseDataService.batchClearCaseData(req);
        return CommonRespUtils.success();
    }

}
