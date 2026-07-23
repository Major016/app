package cn.caijiajia.htestauto.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.appdto.TaskListPageInfo;
import cn.caijiajia.htestauto.common.req.QueryMyTaskListReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.comp.HTestOneComp;
import cn.caijiajia.htestauto.appdto.TaskInfoDTO;
import cn.caijiajia.htestauto.enums.TaskTypeEnum;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@RestController
@RequestMapping
public class TaskController {

    @Resource
    private HTestOneComp hTestOneComp;

    /** 获取任务信息 */
    @GetMapping("/task/get/{taskId}")
    public CommonResp<TaskInfoDTO> getTaskInfo(@PathVariable Long taskId) {
        return CommonRespUtils.success(hTestOneComp.getTaskInfo(taskId));
    }

    /** 查询我的任务列表 */
    @PostMapping("/my/task/list")
    public CommonResp<Object> getMyTaskList(@RequestBody(required = false) QueryMyTaskListReq query) {
        if (query == null) {
            query = new QueryMyTaskListReq();
        }
        if (CollectionUtils.isEmpty(query.getTypeList())) {
            query.setTypeList(TaskTypeEnum.getAutoTask());
        }
        if (StringUtils.isEmpty(query.getTags())) {
            query.setActorList(ImmutableList.of(ParameterThreadLocal.getName()));
        }
        return CommonRespUtils.success(hTestOneComp.getMyTaskList(query));
    }

    /** 资产查询-任务列表 */
    @PostMapping("/assets/task/list")
    public CommonResp<TaskListPageInfo> getTaskList(@RequestBody(required = false) QueryMyTaskListReq query) {
        if (query == null) {
            query = new QueryMyTaskListReq();
        }
        if (CollectionUtils.isEmpty(query.getTypeList())) {
            query.setTypeList(TaskTypeEnum.getAutoTask());
        }
        return CommonRespUtils.success(hTestOneComp.getAssetsTaskList(query));
    }
}
