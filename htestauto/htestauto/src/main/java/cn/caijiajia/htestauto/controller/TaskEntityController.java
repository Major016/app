package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.req.QueryTaskCaseReq;
import cn.caijiajia.htestauto.common.req.web.QueryTaskEntityReq;
import cn.caijiajia.htestauto.common.req.web.TaskEntityBasicVO;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.AddCaseVO;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.TestEntity;
import cn.caijiajia.htestauto.service.TaskEntityService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author hanmei
 * @Description 任务模板
 * @Date 2024/8/19 14:42
 **/
@RestController
@RequestMapping("/task")
public class TaskEntityController {

    @Autowired
    private TaskEntityService taskEntityService;

    /** 查询任务下的模板列表 */
    @PostMapping("/entity/list")
    public CommonResp<PageInfo<TaskEntityBasicVO>> getTaskCaseList(@RequestBody QueryTaskEntityReq req) {
        return CommonRespUtils.success(taskEntityService.getTaskEntityList(req));
    }

    /** 任务新增模板*/
    @PostMapping("/entity/attach")
    public CommonResp<Long> addTaskEntity(@RequestBody TaskEntityBasicVO taskEntityBasicVO) {
        return CommonRespUtils.success(taskEntityService.addTaskEntity(taskEntityBasicVO));
    }

    /** 移除任务模板关联 */
    @GetMapping("/entity/unAttach/{taskId}")
    public CommonResp<Long> unAttachTaskCase(@PathVariable Long taskId, @RequestParam Long entityId) {
        taskEntityService.unAttachTaskEntity(taskId, entityId);
        return CommonRespUtils.success(entityId);
    }




}
