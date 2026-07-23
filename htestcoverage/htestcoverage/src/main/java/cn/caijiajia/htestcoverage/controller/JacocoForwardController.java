package cn.caijiajia.htestcoverage.controller;

import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.common.req.ReportReq;
import cn.caijiajia.htestcoverage.common.resp.ApplicationTestReportResp;
import cn.caijiajia.htestcoverage.common.resp.PageResponse;
import cn.caijiajia.htestcoverage.common.resp.SprintTestReportResp;
import cn.caijiajia.htestcoverage.service.JacocoForwardService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liyuhong
 * @description: jacoco forward controller 生产环境需要调用到sit环境的走以下api
 * @date 2020-09-17 18:53
 **/
@RestController
@RequestMapping("/jacoco/forward")
@Api(tags = "jacoco forward相关接口")
public class JacocoForwardController {

    @Autowired
    private JacocoForwardService jacocoForwardService;

    /**
     * 生成应用测试覆盖率html xml文件
     *
     * @param appName
     * @param reportReq
     */
    @PostMapping("/{appName}/test-report")
    public void generateReport(@PathVariable("appName") String appName,
                               @RequestBody ReportReq reportReq) {
        jacocoForwardService.generateReport(appName, reportReq);
    }

    /**
     * 生成jacoco exec文件
     *
     * @param jacocoBo
     */
    @PostMapping("/exec")
    public void generateExec(@RequestBody JacocoBo jacocoBo) {
        jacocoBo.setComputeSummary(true);
        jacocoForwardService.generateExec(jacocoBo);
    }

    /**
     * 查询应用测试报告
     *
     * @param appName
     * @param version
     * @param pageSize
     * @param pageNum
     * @return
     */
    @GetMapping("/application-test-reports")
    public PageResponse<ApplicationTestReportResp> getApplicationTestReport(@RequestParam(value = "appName", required = false) String appName,
                                                                            @RequestParam(value = "version", required = false) Integer version,
                                                                            @RequestParam("pageSize") Integer pageSize,
                                                                            @RequestParam("pageNum") Integer pageNum) {
        return jacocoForwardService.getApplicationTestReport(appName, version, pageSize, pageNum);
    }

    /**
     * 根据应用名查询制品号
     *
     * @param appName
     * @return
     */
    @GetMapping("/application-test-reports/{appName}/versions")
    public List<String> getApplicationTestVersion(@PathVariable(value = "appName") String appName) {
        return jacocoForwardService.getApplicationTestVersion(appName);
    }

    /**
     * 查下sprint测试报告
     *
     * @param appName
     * @param reportName
     * @param pageSize
     * @param pageNum
     * @return
     */
    @GetMapping("/sprint-test-reports")
    public PageResponse<SprintTestReportResp> getSprintTestReport(@RequestParam(value = "appName", required = false) String appName,
                                                                  @RequestParam(value = "reportName", required = false) String reportName,
                                                                  @RequestParam(value = "type", required = false) String type,
                                                                  @RequestParam(value = "version", required = false) String version,
                                                                  @RequestParam(value = "reportId", required = false) Long reportId,
                                                                  @RequestParam("pageSize") Integer pageSize,
                                                                  @RequestParam("pageNum") Integer pageNum) {
        return jacocoForwardService.getSprintTestReport(appName, reportName, type, version, reportId, pageSize, pageNum);
    }

    /**
     * 根据id 删除报告
     *
     * @param id
     */
    @DeleteMapping("/sprint-test-reports/{id}")
    public void deleteSprintTestReport(@PathVariable("id") Long id) {
        jacocoForwardService.deleteById(id);
    }

    /**
     * 修改版本信息
     *
     * @param appName
     * @param reportReq
     * @return
     */
    @PutMapping("/sprint-test-reports/{appName}/update")
    public void updateSprintTestReport(@PathVariable(value = "appName") String appName,
                                       @RequestBody ReportReq reportReq) {
        reportReq.setAppName(appName);
        jacocoForwardService.updateSprintTestReport(appName, reportReq);
    }

    /**
     * 合并多个版本的exec文件
     *
     * @param appName
     * @param reportReq
     */
    @PostMapping("/exec/merge/{appName}")
    public void mergeExec(@PathVariable("appName") String appName,
                          @RequestBody ReportReq reportReq) {
        jacocoForwardService.mergeExec(appName, reportReq);
    }
}
