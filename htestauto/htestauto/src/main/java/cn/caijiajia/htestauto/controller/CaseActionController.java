package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.AddCaseActionReq;
import cn.caijiajia.htestauto.common.req.QueryCaseActionReq;
import cn.caijiajia.htestauto.common.req.SortCaseActionReq;
import cn.caijiajia.htestauto.common.req.UpdateCaseActionReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.CaseActionInfoVO;
import cn.caijiajia.htestauto.common.vo.CasePreActionVO;
import cn.caijiajia.htestauto.service.CaseDataActionService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/28
 */
@RestController
public class CaseActionController {

    @Resource
    private CaseDataActionService caseDataActionService;

    /** 查询用例前后置动作 */
    @PostMapping("/case/action/list")
    public CommonResp<PageInfo<CaseActionInfoVO>> getCaseActionList(@RequestBody QueryCaseActionReq req) {
        return CommonRespUtils.success(caseDataActionService.getCaseActionList(req));
    }

    /** 删除指定前后置动作 */
    @PostMapping("/case/action/{id}")
    public CommonResp<String> deleteCaseAction(@PathVariable Long id) {
        caseDataActionService.deleteById(id);
        return CommonRespUtils.success();
    }

    /** 所有前置动作重新排序 */
    @PostMapping("/case/action/sort")
    public CommonResp<List<CaseActionInfoVO>> sortSubCase(@RequestBody SortCaseActionReq req) {
        caseDataActionService.sortCaseAction(req.getIds());
        return CommonRespUtils.success(Collections.emptyList());
    }

    /** 查询当前用例的前置动作，若当前为子用例，还需查询前面的子用例的数据(编辑复合型参数使使用)
     * @param caseId 用例ID
     * @param env    环境，默认=SIT
     * */
    @GetMapping("/case/pre-action/{caseId}")
    public CommonResp<List<CasePreActionVO>> getCasePreAction(@PathVariable Long caseId,
                                                  @RequestParam(required = false, defaultValue = "SIT") String env) {
        return CommonRespUtils.success(caseDataActionService.getPreActionVO(caseId, env));
    }

    /** 新增前后置动作 */
    @PostMapping("/case/action/add")
    public CommonResp<Long> addCaseAction(@RequestBody AddCaseActionReq req) {
        return caseDataActionService.addCaseAction(req);
    }

    /** 修改前后置动作 */
    @ApiOperation("修改前后置动作")
    @PutMapping("/case/action/{id}")
    public CommonResp<String> updateCaseAction(@PathVariable Long id, @RequestBody UpdateCaseActionReq req) {
        caseDataActionService.updateCaseAction(id, req);
        return CommonRespUtils.success();
    }
}
