package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.AddCaseVO;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.CaseInfoTaskStatusDO;
import cn.caijiajia.htestauto.service.CaseInfoService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
@RestController
@RequestMapping("/task")
public class TaskCaseController {

    @Resource
    private CaseInfoService caseInfoService;


    /** 查询任务下的用例列表 */
    @PostMapping("/case/list")
    public CommonResp<PageInfo<CaseInfoTaskStatusDO>> getTaskCaseList(@RequestBody QueryTaskCaseReq req) {
        return CommonRespUtils.success(caseInfoService.getTaskCaseList(req));
    }

    /** 任务新增用例 */
    @PostMapping("/case/add")
    public CommonResp<Long> addTaskCase(@RequestBody AddCaseVO addCaseVO) {
        return CommonRespUtils.success(caseInfoService.addTaskCase(addCaseVO));
    }

    /** 任务关联用例 */
    @PostMapping("/case/attach")
    public CommonResp<String> attachTaskCase(@RequestBody AttachTaskCaseReq req) {
        caseInfoService.attachTaskCase(req);
        return CommonRespUtils.success();
    }

    /** 移除任务关联用例-旧接口 */
    @PostMapping("/case/unAttach/{taskId}")
    public CommonResp<List<Long>> unAttachTaskCase(@PathVariable Long taskId, @RequestBody List<Long> caseIds) {
        List<Long> testIds = caseInfoService.unAttachTaskCase(taskId, caseIds);
        return CommonRespUtils.success(testIds);
    }

    /** 移除任务关联用例：关系解绑 */
    @PostMapping("/case/remove/{taskId}")
    public CommonResp removeTaskCase(@PathVariable Long taskId, @RequestBody List<Long> caseIds) {
        caseInfoService.removeTaskCase(taskId, caseIds);
        return CommonRespUtils.success();
    }

    /** 编辑用例信息，htestone使用 */
    @PostMapping("/case/info/update")
    public CommonResp<String> updateCase(@RequestBody CaseBaseReq req) {
        caseInfoService.updateCaseInfo(req);
        return CommonRespUtils.success();
    }

    /** 编辑用例信息，htestone使用 */
    @PostMapping("/case/project/update")
    public CommonResp<String> updateCaseProject(@RequestBody UpdateCaseProjectReq req) {
        caseInfoService.updateCaseProject(req);
        return CommonRespUtils.success();
    }

    /** 编辑用例信息，htestone使用 */
    @PostMapping("/case/node/update")
    public CommonResp<String> updateCaseNode(@RequestBody List<UpdateCaseNodeReq> req) {
        caseInfoService.updateCaseNode(req);
        return CommonRespUtils.success();
    }

    @GetMapping("/case/project/list")
    public CommonResp<List<UpdateCaseProjectReq>> getCaseProjectList() {
        return CommonRespUtils.success(caseInfoService.getCaseProjectList());
    }
}
