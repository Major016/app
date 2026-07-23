package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.domain.TaskRequirementScoreDetail;
import cn.caijiajia.htestconfig.service.TaskRequirementScoreDetailService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 需求分析评分依据控制器
 */
@RestController
@RequestMapping("/task/requirement/score")
@Slf4j
public class TaskRequirementScoreDetailController {

    @Resource
    private TaskRequirementScoreDetailService taskRequirementScoreDetailService;

    /**
     * 分页查询评分依据
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<TaskRequirementScoreDetail>> list(@RequestBody(required = false) TaskRequirementScoreDetail req,
                                                                 @RequestParam(defaultValue = "1") int pageNum,
                                                                 @RequestParam(defaultValue = "10") int pageSize) {
        return CommonRespUtil.success("成功", taskRequirementScoreDetailService.queryList(req, pageNum, pageSize));
    }

    /**
     * 根据需求分析ID查询所有评分依据
     */
    @GetMapping("/analysis/{analysisId}")
    public CommonResp<List<TaskRequirementScoreDetail>> listByAnalysisId(@PathVariable Long analysisId) {
        return CommonRespUtil.success("查询成功", taskRequirementScoreDetailService.listByAnalysisId(analysisId));
    }

    /**
     * 根据ID查询评分依据
     */
    @GetMapping("/{id}")
    public CommonResp<TaskRequirementScoreDetail> get(@PathVariable Long id) {
        return CommonRespUtil.success("查询成功", taskRequirementScoreDetailService.getById(id));
    }

    /**
     * 新增评分依据
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody TaskRequirementScoreDetail req) {
        return CommonRespUtil.success("新增成功", taskRequirementScoreDetailService.save(req));
    }

    /**
     * 更新评分依据
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> update(@PathVariable Long id, @RequestBody TaskRequirementScoreDetail req) {
        taskRequirementScoreDetailService.update(id, req);
        return CommonRespUtil.success("更新成功");
    }

    /**
     * 删除评分依据
     */
    @DeleteMapping("/{id}")
    public CommonResp<String> delete(@PathVariable Long id) {
        taskRequirementScoreDetailService.deleteById(id);
        return CommonRespUtil.success("删除成功");
    }
}

