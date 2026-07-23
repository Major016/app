package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.TaskExecutionLogQueryReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.TaskExecutionLog;
import cn.caijiajia.htestconfig.dto.OssFileContentResp;
import cn.caijiajia.htestconfig.service.TaskExecutionLogService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 任务执行日志控制器
 */
@RestController
@RequestMapping("/task/execution/log")
@Slf4j
public class TaskExecutionLogController {

    @Resource
    private TaskExecutionLogService taskExecutionLogService;

    /**
     * 分页查询执行日志
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<TaskExecutionLog>> list(@RequestBody(required = false) TaskExecutionLogQueryReq req) {
        return CommonRespUtil.success("成功", taskExecutionLogService.queryList(req));
    }

    /**
     * 根据任务ID查询所有执行日志
     */
    @GetMapping("/task/{taskId}")
    public CommonResp<List<TaskExecutionLog>> listByTaskId(@PathVariable Long taskId) {
        return CommonRespUtil.success("查询成功", taskExecutionLogService.listByTaskId(taskId));
    }

    /**
     * 根据任务ID和处理类型查询执行日志
     */
    @GetMapping("/task/{taskId}/type/{processType}")
    public CommonResp<List<TaskExecutionLog>> listByTaskIdAndProcessType(@PathVariable Long taskId, @PathVariable Integer processType) {
        return CommonRespUtil.success("查询成功", taskExecutionLogService.listByTaskIdAndProcessType(taskId, processType));
    }

    /**
     * 根据ID查询执行日志
     */
    @GetMapping("/{id}")
    public CommonResp<TaskExecutionLog> get(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", taskExecutionLogService.getById(id));
    }

    /**
     * 新增执行日志
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody TaskExecutionLog req) {
        return CommonRespUtil.success("新增成功", taskExecutionLogService.save(req));
    }

    /**
     * 更新执行日志
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody TaskExecutionLog req) {
        taskExecutionLogService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 删除执行日志
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        taskExecutionLogService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }


    /**
     * 获取OSS文件详情
     * @param id 执行日志ID
     * @return OSS文件内容
     */
    @GetMapping("/detail/{id}")
    public CommonResp<OssFileContentResp> getOssDetail(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", taskExecutionLogService.getOssResultById(id));
    }
}

