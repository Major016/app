package cn.caijiajia.htestcoverage.service;

import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.common.req.ReportReq;
import cn.caijiajia.htestcoverage.common.resp.PageResponse;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReport;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReportHtml;
import cn.caijiajia.htestcoverage.domain.CodeIncrementCoverage;
import cn.caijiajia.htestcoverage.domain.SprintTestReport;

import java.util.List;

/**
 * @author liyuhong
 * @description: 将prod请求转发到对应环境
 * @date 2020-09-16 13:50
 **/
public interface JacocoForwardService {
    /**
     * 调用sit环境 生成exec文件
     *
     * @param jacocoBo
     */
    void generateExec(JacocoBo jacocoBo);

    /**
     * 生成jacoco 测试报告
     *
     * @param appName
     * @param reportReq
     */
    void generateReport(String appName, ReportReq reportReq);

    /**
     * 查询测试报告数据
     *
     * @return
     */
    PageResponse getApplicationTestReport(String appName, Integer version, Integer pageSize, Integer pageNum);

    /**
     * 根据应用名查询版本信息
     *
     * @param appName
     * @return
     */
    List<String> getApplicationTestVersion(String appName);

    /**
     * 查下sprint测试报告
     *
     * @param appName
     * @param reportName
     * @param pageSize
     * @param pageNum
     * @return
     */
    PageResponse getSprintTestReport(String appName, String reportName, String type, String version, Long reportId, Integer pageSize, Integer pageNum);

    /**
     * 根据id 删除报告
     *
     * @param id
     */
    void deleteById(Long id);

    /**
     * 修改sprint 版本信息
     *
     * @param appName
     * @param reportReq
     */
    void updateSprintTestReport(String appName, ReportReq reportReq);

    /**
     * 合并多个版本的xml文件
     */
    void mergeExec(String appName, ReportReq reportReq);

    List<ApplicationTestReport> getTestReportListForSync(Long id);

    List<ApplicationTestReportHtml> getTestReportHtmlListForSync(Long id);

    List<SprintTestReport> getSprintReportListForSync(Long id);

    List<CodeIncrementCoverage> getCodeIncrementCoverageListForSync(Long id);

    String forwardGetData(Long id, String url);
}