package cn.caijiajia.htestcoverage.service;

import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.common.req.ReportReq;
import cn.caijiajia.htestcoverage.common.resp.PageResponse;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReport;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReportHtml;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * @author weiwenzhe
 * @date 2020/9/10
 */
public interface ApplicationTestReportService {
//    /**
//     * 根据应用名查询jacoco app
//     *
//     * @param appName
//     * @return
//     */
//    JacocoAppResp getJacocoApp(String appName);

//    /**
//     * 启用禁用应用单测覆盖率
//     *
//     * @param appName
//     * @param operate
//     */
//    void saveOrUpdateJacocoApp(String appName, boolean operate);

    /**
     * 生成jacoco test report并上传oss
     *
     * @param appName
     * @param reportReq
     */
    void generateTestReport(String appName, ReportReq reportReq);

    /**
     * 调用sit环境 生成exec文件
     *
     * @param jacocoBo
     */
    void generateExec(JacocoBo jacocoBo) throws ExecutionException, InterruptedException, IOException;

    /**
     * 查询测试报告数据
     *
     * @return
     */
    PageResponse getApplicationTestReport(String appName, Integer version, Integer pageSize, Integer pageNum);

    List<String> getApplicationTestVersion(String appName);


    /**
     * 合并多个版本的exec文件
     */
    void mergeExec(String appName, ReportReq reportReq);

    List<ApplicationTestReport> getTestReportListForSync(Long id);

    List<ApplicationTestReportHtml> getTestReportHtmlListForSync(Long id);


    /**
     * 格式化为百分数
     */
    String percentFormat(String origin);

}