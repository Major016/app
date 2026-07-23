package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.TaskManagementAddReq;
import cn.caijiajia.htestconfig.common.req.TaskManagementQueryReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.TaskManagement;
import cn.caijiajia.htestconfig.service.TaskManagementService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 任务管理控制器
 */
@RestController
@RequestMapping("/task/management")
@Slf4j
public class TaskManagementController {

    @Resource
    private TaskManagementService taskManagementService;

    /**
     * 分页查询任务
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<TaskManagement>> list(@RequestBody(required = false) TaskManagementQueryReq req) {
        return CommonRespUtil.success("成功", taskManagementService.queryList(req));
    }

    /**
     * 根据ID查询任务
     */
    @GetMapping("/{id}")
    public CommonResp<TaskManagement> get(@PathVariable Long id) {
        return CommonRespUtil.getSuccess(taskManagementService.getById(id));
    }

    /**
     * 新增任务
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody TaskManagementAddReq req) {
        return CommonRespUtil.success("新增成功", taskManagementService.save(req));
    }

    /**
     * 更新任务
     */
    @PutMapping("/update")
    public CommonResp<String> update(@RequestBody TaskManagement req) {
        taskManagementService.update(req);
        return CommonRespUtil.getSuccess("更新成功");
    }

    /**
     * 删除任务
     */
    @PostMapping("/delete")
    public CommonResp<String> delete(@RequestBody TaskManagement req) {
        taskManagementService.deleteById(req);
        return CommonRespUtil.success("删除成功");
    }

    @GetMapping("/run")
    public CommonResp<String> run(@RequestBody TaskManagement req) {
        taskManagementService.taskRun(req);
        return CommonRespUtil.success("请求成功");
    }

}

