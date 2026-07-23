package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.TaskTestcaseGenerateQueryReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.TaskTestcaseGenerate;
import cn.caijiajia.htestconfig.service.TaskTestcaseGenerateService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用例生成控制器
 */
@RestController
@RequestMapping("/task/testcase/generate")
@Slf4j
public class TaskTestcaseGenerateController {

    @Resource
    private TaskTestcaseGenerateService taskTestcaseGenerateService;

    /**
     * 分页查询用例
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<TaskTestcaseGenerate>> list(@RequestBody(required = false) TaskTestcaseGenerateQueryReq req) {
        return CommonRespUtil.success("成功", taskTestcaseGenerateService.queryList(req));
    }

    /**
     * 根据任务ID查询所有用例
     */
    @GetMapping("/task/{taskId}")
    public CommonResp<List<TaskTestcaseGenerate>> listByTaskId(@PathVariable Long taskId) {
        return CommonRespUtil.success("查询成功", taskTestcaseGenerateService.listByTaskId(taskId));
    }

    /**
     * 根据ID查询用例
     */
    @GetMapping("/{id}")
    public CommonResp<TaskTestcaseGenerate> get(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", taskTestcaseGenerateService.getById(id));
    }

    /**
     * 新增用例
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody TaskTestcaseGenerate req) {
        return CommonRespUtil.success("新增成功", taskTestcaseGenerateService.save(req));
    }

    /**
     * 更新用例
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody TaskTestcaseGenerate req) {
        taskTestcaseGenerateService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 删除用例
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        taskTestcaseGenerateService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}

