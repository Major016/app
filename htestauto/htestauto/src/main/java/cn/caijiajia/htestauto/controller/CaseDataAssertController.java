package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.CasePassAssertInfoVO;
import cn.caijiajia.htestauto.common.vo.CasePassValueVO;
import cn.caijiajia.htestauto.domain.CaseDataAssert;
import cn.caijiajia.htestauto.dto.enums.CaseAssertTypeEnum;
import cn.caijiajia.htestauto.service.CaseDataAssertService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/25
 */
@RestController
@Api(value = "用例传值和检查点")
public class CaseDataAssertController {

    @Resource
    private CaseDataAssertService caseDataAssertService;

    /** 添加检查点 */
    @PostMapping("/case/assert")
    @ApiOperation("用例新增检查点")
    public CommonResp<Long> addCaseAssert(@RequestBody AddAssertReq req) {
        return CommonRespUtils.success(caseDataAssertService.addCheck(req));
    }

    /** 修改检查点 */
    @PutMapping("/case/assert/{id}")
    @ApiOperation("修改检查点")
    public CommonResp<String> updateCaseAssert(@PathVariable Long id, @RequestBody AddAssertReq req) {
        caseDataAssertService.updateCheck(id, req);
        return CommonRespUtils.success();
    }

    /** 用例新增传值 */
    @PostMapping("/case/pass-value")
    @ApiOperation("用例新增传值")
    public CommonResp<Long> addCasePassValue(@RequestBody AddPassValueReq req) {
        return CommonRespUtils.success(caseDataAssertService.addPassValue(req));
    }

    /** 修改传值 */
    @PutMapping("/case/pass-value/{id}")
    @ApiOperation("修改用例传值")
    public CommonResp<String> updateCasePassValue(@PathVariable Long id, @RequestBody AddPassValueReq req) {
        caseDataAssertService.updatePassValue(id, req);
        return CommonRespUtils.success();
    }

    /** 用例传值和检查点排序 */
    @PostMapping("/case/assert/sort")
    @ApiOperation("用例传值和检查点排序")
    public CommonResp<List<CaseDataAssert>> updateCasePassValue(@RequestBody SortCaseActionReq req) {
        caseDataAssertService.sortPassAndAssert(req.getIds());
        return CommonRespUtils.success(Collections.emptyList());
    }

    /** 查询用例传值，编辑复合型变量时使用
     * 当前为单用例，返回为空
     * 当前为子用例，返回前面的子用例设置的传值
     * */
    @ApiOperation("获取用例传值")
    @PostMapping("/case/pass-value/list")
    public CommonResp<PageInfo<CasePassValueVO>> getCasePassValueList(@RequestBody QueryCasePassValueReq req) {
        if (CollectionUtils.isEmpty(req.getTypeList())) {
            req.setTypeList(ImmutableList.of(CaseAssertTypeEnum.PASS.getCode()));
        }
        return CommonRespUtils.success(caseDataAssertService.getCasePassValue(req));
    }

    @ApiOperation("查询指定用例的传值和检查点")
    @PostMapping("/case/assert/list")
    public CommonResp<PageInfo<CasePassAssertInfoVO>> queryCaseAssertList(@RequestBody QueryCaseAssertReq req) {
        return CommonRespUtils.success(caseDataAssertService.getCaseAssertInfoList(req));
    }

    @ApiOperation("删除指定传值和检查点")
    @PostMapping("/case/assert/{id}")
    public CommonResp<String> queryCaseAssertList(@PathVariable Long id) {
        caseDataAssertService.deleteById(id);
        return CommonRespUtils.success();
    }

    /** 获取指定传值或检查点详情 */
    @ApiOperation("获取指定传值或检查点详情")
    @GetMapping("/case/assert/{id}")
    public CommonResp<CasePassAssertInfoVO> getById(@PathVariable Long id) {
        return CommonRespUtils.success(caseDataAssertService.getById(id));
    }
}
