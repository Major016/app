package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.web.EntityStatusTurnReq;
import cn.caijiajia.htestauto.common.req.web.SwapParamReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.service.CaseDataService;
import cn.caijiajia.htestauto.service.CaseDataWebService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/27 14:10
 **/
@RestController
@Api(value = "WEB自动化用例参数数据相关")
@RequestMapping("/web")
public class CaseDataWebController {

    @Resource
    private CaseDataService caseDataService;

    @Resource
    private CaseDataWebService caseDataWebService;

    /** 获取web自动化用例数据 */
    @GetMapping("/case/data/{id}")
    @ApiOperation("获取web用例请求参数")
    public CommonResp<TestEntityContentVO> getCaseData(@PathVariable Long id,
                                                       @RequestParam(required = false, defaultValue = "SIT") String env,
                                                       @RequestParam(required = false) Integer flag ) {
        return CommonRespUtils.success(caseDataWebService.getWebCaseData(id, env,flag));
    }

    /** 用例数据-模板参数启用禁用 */
    @PostMapping("/case/status/turn")
    public CommonResp turnStatus(@RequestBody EntityStatusTurnReq req) {
        caseDataWebService.turnStatus(req);
        return CommonRespUtils.success();
    }

    /** 用例数据-模板参数启用禁用 */
    @PostMapping("/case/status/batch/turn")
    public CommonResp turnStatus(@RequestBody List<EntityStatusTurnReq> req) {
        caseDataWebService.batchTurnStatus(req);
        return CommonRespUtils.success();
    }

    /**
     * WEB/JOB/DATA测试之模板参数，参数输入值右键新增【交换参数输入值】
     */
    @PostMapping("/case/data/swap")
    public CommonResp swapCaseData(@RequestBody SwapParamReq req) {
        caseDataWebService.swapCaseData(req);
        return CommonRespUtils.success();
    }

}
