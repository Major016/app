package cn.caijiajia.htestcoverage.controller;

import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.common.enums.CodeEnum;
import cn.caijiajia.htestcoverage.common.req.ReportReq;
import cn.caijiajia.htestcoverage.common.resp.ApplicationTestReportResp;
import cn.caijiajia.htestcoverage.common.resp.CommonResp;
import cn.caijiajia.htestcoverage.common.resp.PageResponse;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReport;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReportHtml;
import cn.caijiajia.htestcoverage.jacoco.JacocoCollector;
import cn.caijiajia.htestcoverage.service.ApplicationTestReportService;
import cn.caijiajia.htestcoverage.service.BettercdsService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author weiwenzhe
 * @description 处理测试覆盖率相关API
 * @date 2020/9/10
 */
@RestController
@RequestMapping("/jacoco/generate")
@Api(tags = "jacoco测试覆盖率相关接口")
public class ApplicationTestReportController {

    @Autowired
    private ApplicationTestReportService applicationTestReportService;

    @Autowired
    private JacocoCollector jacocoCollector;

    @Autowired
    private BettercdsService bettercdsService;


    /**
     * 根据应用制品版本生成测试覆盖率文件
     *
     * @param appName
     * @param reportReq
     */
    @Deprecated
    @PostMapping("/{appName}/test-report")
    public CommonResp generateReport(@PathVariable("appName") String appName,
                                     @RequestBody ReportReq reportReq) {
        try {
            reportReq.setAppName(appName);
            applicationTestReportService.generateTestReport(appName, reportReq);
        } catch (Exception e) {
            return CommonResp.fail(CodeEnum.SERVICE_ERROR, e.getMessage());
        }
        return CommonResp.success();
    }

    /**
     * 生成jacoco exec文件
     *
     * @param jacocoBo
     */
    @PostMapping("/exec")
    public CommonResp<Object> generateExec(@RequestBody JacocoBo jacocoBo) {
        try {
            applicationTestReportService.generateExec(jacocoBo);
            return CommonResp.success();
        } catch (Exception e) {
            return CommonResp.fail(CodeEnum.SERVICE_ERROR, e.getMessage());
        }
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
        return applicationTestReportService.getApplicationTestReport(appName, version, pageSize, pageNum);
    }


    /**
     * 根据应用名查询版本信息
     *
     * @param appName
     * @return
     */
    @GetMapping("/application-test-reports/{appName}/versions")
    public List<String> getApplicationTestVersion(@PathVariable(value = "appName") String appName) {
        return applicationTestReportService.getApplicationTestVersion(appName);
    }

//    /**
//     * 查下sprint测试报告
//     * @param appName
//     * @param reportName
//     * @param version
//     * @param pageSize
//     * @param pageNum
//     * @return
//     */
//    @GetMapping("/sprint-test-reports")
//    public PageResponse<SprintTestReportResp> getSprintTestReport(@RequestParam(value = "appName",required = false) String appName,
//                                                                  @RequestParam(value = "reportName",required = false) String reportName,
//                                                                  @RequestParam(value = "type",required = false) String type,
//                                                                  @RequestParam(value = "version",required = false) String version,
//                                                                  @RequestParam(value = "reportId",required = false) Long reportId,
//                                                                  @RequestParam("pageSize") Integer pageSize,
//                                                                  @RequestParam("pageNum") Integer pageNum){
//        return applicationTestReportService.getSprintTestReport(appName,reportName,type,version,reportId,pageSize,pageNum);
//    }
//
//    /**
//     * 根据id 删除报告
//     * @param id
//     */
//    @DeleteMapping("/sprint-test-reports/{id}")
//    public void deleteSprintTestReport(@PathVariable("id") Long id){
//        applicationTestReportService.deleteById(id);
//    }
//
//
//    /**
//     * 修改版本信息
//     * @param appName
//     * @param reportReq
//     * @return
//     */
//    @PutMapping("/sprint-test-reports/{appName}/update")
//    public void updateSprintTestReport(@PathVariable(value = "appName") String appName,
//                                       @RequestBody ReportReq reportReq){
//        applicationTestReportService.updateSprintTestReport(appName,reportReq);
//    }


    /**
     * 合并多个版本的exec文件
     *
     * @param appName
     * @param reportReq
     */
    @PostMapping("/exec/merge/{appName}")
    public void mergeExec(@PathVariable("appName") String appName,
                          @RequestBody ReportReq reportReq) {
        reportReq.setAppName(appName);
        applicationTestReportService.mergeExec(appName, reportReq);
    }

    /**
     * 获取list用于同步数据
     *
     * @param id
     * @return
     */
    @GetMapping("/get/test-reports")
    public List<ApplicationTestReport> getTestReportListForSync(@RequestParam("id") Long id) {
        return applicationTestReportService.getTestReportListForSync(id);
    }

    @GetMapping("/get/test-reports-html")
    public List<ApplicationTestReportHtml> getTestReportHtmlListForSync(@RequestParam("id") Long id) {
        return applicationTestReportService.getTestReportHtmlListForSync(id);
    }
}
