package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.TaskRuleExtractQueryReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.TaskRuleExtract;
import cn.caijiajia.htestconfig.service.TaskRuleExtractService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 规则提取控制器
 */
@RestController
@RequestMapping("/task/rule/extract")
@Slf4j
public class TaskRuleExtractController {

    @Resource
    private TaskRuleExtractService taskRuleExtractService;

    /**
     * 分页查询规则
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<TaskRuleExtract>> list(@RequestBody(required = false) TaskRuleExtractQueryReq req) {
        return CommonRespUtil.success("成功", taskRuleExtractService.queryList(req));
    }

    /**
     * 根据任务ID查询所有规则
     */
    @GetMapping("/task/{taskId}")
    public CommonResp<List<TaskRuleExtract>> listByTaskId(@PathVariable Long taskId) {
        return CommonRespUtil.success("查询成功", taskRuleExtractService.listByTaskId(taskId));
    }

    /**
     * 根据ID查询规则
     */
    @GetMapping("/{id}")
    public CommonResp<TaskRuleExtract> get(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", taskRuleExtractService.getById(id));
    }

    /**
     * 新增规则
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody TaskRuleExtract req) {
        return CommonRespUtil.success("新增成功", taskRuleExtractService.save(req));
    }

    /**
     * 更新规则
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody TaskRuleExtract req) {
        taskRuleExtractService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 删除规则
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        taskRuleExtractService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}

