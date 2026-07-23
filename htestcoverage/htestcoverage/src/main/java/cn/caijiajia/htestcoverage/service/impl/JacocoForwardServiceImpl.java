package cn.caijiajia.htestcoverage.service.impl;

import cn.caijiajia.feign.client.HttpClientTemplate;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestcoverage.acl.bettercds.impl.BettercdsFeign;
import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.common.req.ReportReq;
import cn.caijiajia.htestcoverage.common.resp.PageResponse;
import cn.caijiajia.htestcoverage.configuration.Configs;
import cn.caijiajia.htestcoverage.constant.CommonConstants;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReport;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReportHtml;
import cn.caijiajia.htestcoverage.domain.CodeIncrementCoverage;
import cn.caijiajia.htestcoverage.domain.SprintTestReport;
import cn.caijiajia.htestcoverage.service.BettercdsService;
import cn.caijiajia.htestcoverage.service.GeneralService;
import cn.caijiajia.htestcoverage.service.JacocoForwardService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author liyuhong
 * @description: 将prod请求转发到对应环境
 * @date 2020-09-16 13:50
 **/
@Service
@Slf4j
public class JacocoForwardServiceImpl implements JacocoForwardService {

    @Autowired
    private HttpClientTemplate httpClientTemplate;

    @Autowired
    private GeneralService generalService;

    @Autowired
    private BettercdsService bettercdsService;

    @Autowired
    private Configs configs;

    private static final String GENERATE_EXEC_URL = CommonConstants.JACOCO_BASE_URL + "/exec";
    private static final String GENERATE_REPORT_URL = CommonConstants.JACOCO_BASE_URL + "/%s/test-report";
    private static final String SELECT_REPORT_URL = CommonConstants.JACOCO_BASE_URL + "/application-test-reports";
    private static final String SELECT_REPORT_VERSION_URL = CommonConstants.JACOCO_BASE_URL + "/application-test-reports/%s/versions";
    private static final String SELECT_SPRINT_URL = CommonConstants.JACOCO_BASE_URL + "/sprint-test-reports";
    private static final String DELETE_SPRINT_URL = CommonConstants.JACOCO_BASE_URL + "/sprint-test-reports/%s";
    private static final String UPDATE_SPRINT_URL = CommonConstants.JACOCO_BASE_URL + "/sprint-test-reports/%s/update";
    private static final String GENERATE_MERGE_URL = CommonConstants.JACOCO_BASE_URL + "/exec/merge/%s";
    //同步jacoco数据
    private static final String SYNC_APPLICATION_TEST_REPORT = CommonConstants.JACOCO_BASE_URL + "/get/test-reports";
    private static final String SYNC_APPLICATION_TEST_REPORT_HTML = CommonConstants.JACOCO_BASE_URL + "/get/test-reports-html";
    private static final String SYNC_SPRINT_TEST_REPORT = CommonConstants.JACOCO_BASE_URL + "/get/sprint-reports";
    private static final String SYNC_CODE_INCREMENT_COVERAGE = CommonConstants.JACOCO_BASE_URL + "/get/code-increment-coverage";

    /**
     * 调用sit环境 生成exec文件
     *
     * @param jacocoBo
     */
    public void generateExec(JacocoBo jacocoBo) {
        String requestJson = JSON.toJSONString(jacocoBo);
        ParameterThreadLocal.setRequestChannel(null);
        log.info("[全量覆盖率]转发sit环境生成应用exec文件");
        httpClientTemplate.doPostJson(generalService.getFullUrl(configs.getJacocoEnv(), GENERATE_EXEC_URL), requestJson, null, null);

    }

    /**
     * 生成jacoco 测试报告
     *
     * @param appName
     * @param reportReq
     */
    public void generateReport(String appName, ReportReq reportReq) {
        //默认使用最新制品
        if (reportReq.getVersion() == null && StringUtils.isEmpty(reportReq.getVersions())) {
            //todo：获取部署信息
////        获取部署信息    ApplicationDeploymentInfoDO deploymentInfo = bettercdsService.queryLatestDeploymentInfo(appName, EnvType.SIT.name());
//            if (deploymentInfo != null) {
//                reportReq.setVersion(deploymentInfo.getProductVersion());
//            }
        }
        log.info("[全量覆盖率]转发sit环境生成应用{}-{}测试报告", appName, reportReq.getVersion());
        String requestJson = JSON.toJSONString(reportReq);
        ParameterThreadLocal.setRequestChannel(null);
        httpClientTemplate.doPostJson(generalService.getFullUrl(configs.getJacocoEnv(), String.format(GENERATE_REPORT_URL, appName)), requestJson, null, null);
    }

    /**
     * 查询测试报告数据
     *
     * @return
     */
    public PageResponse getApplicationTestReport(String appName, Integer version, Integer pageSize, Integer pageNum) {
        log.info("[全量覆盖率]转发sit环境查询应用{}-{}测试报告", appName, version);
        Map<String, String> parameters = new HashMap<>(16);
        if (StringUtils.isNotBlank(appName)) {
            parameters.put("appName", appName);
        }
        if (null != version) {
            parameters.put("version", version + "");
        }
        if (null != pageSize) {
            parameters.put("pageSize", pageSize + "");
        }
        if (null != pageNum) {
            parameters.put("pageNum", pageNum + "");
        }
        ParameterThreadLocal.setRequestChannel(null);
        String result = httpClientTemplate.doGet(generalService.getFullUrl(configs.getJacocoEnv(), SELECT_REPORT_URL), parameters, null, null);
        if (StringUtils.isNotBlank(result)) {
            return JSON.parseObject(result, PageResponse.class);
        }
        return null;
    }

    /**
     * 根据应用名查询版本信息
     *
     * @param appName
     * @return
     */
    public List<String> getApplicationTestVersion(String appName) {
        ParameterThreadLocal.setRequestChannel(null);
        String result = httpClientTemplate.doGet(generalService.getFullUrl(configs.getJacocoEnv(), String.format(SELECT_REPORT_VERSION_URL, appName)), null, null, null);
        if (StringUtils.isNotBlank(result)) {
            return JSON.parseObject(result, List.class);
        }
        return null;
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
    public PageResponse getSprintTestReport(String appName, String reportName, String type, String version, Long reportId, Integer pageSize, Integer pageNum) {
        log.info("[全量覆盖率]转发sit环境查询应用{}-{}测试报告", appName, reportName);
        Map<String, String> parameters = new HashMap<>(16);
        if (StringUtils.isNotBlank(appName)) {
            parameters.put("appName", appName);
        }
        if (null != reportName) {
            parameters.put("reportName", reportName);
        }
        if (null != type) {
            parameters.put("type", type + "");
        } else {
            parameters.put("type", "coverage");
        }
        if (null != version) {
            parameters.put("version", version);
        }
        if (null != reportId) {
            parameters.put("reportId", reportId + "");
        }
        if (null != pageSize) {
            parameters.put("pageSize", pageSize + "");
        }
        if (null != pageNum) {
            parameters.put("pageNum", pageNum + "");
        }
        ParameterThreadLocal.setRequestChannel(null);
        String result = httpClientTemplate.doGet(generalService.getFullUrl(configs.getJacocoEnv(), SELECT_SPRINT_URL), parameters, null, null);
        if (StringUtils.isNotBlank(result)) {
            return JSON.parseObject(result, PageResponse.class);
        }
        return null;
    }

    /**
     * 根据id 删除报告
     *
     * @param id
     */
    public void deleteById(Long id) {
        ParameterThreadLocal.setRequestChannel(null);
        httpClientTemplate.doDeleteJson(generalService.getFullUrl(configs.getJacocoEnv(), String.format(DELETE_SPRINT_URL, id)), null, null, null);
    }

    /**
     * 修改sprint 版本信息
     *
     * @param appName
     * @param reportReq
     */
    public void updateSprintTestReport(String appName, ReportReq reportReq) {
        log.info("[全量覆盖率]转发sit修改迭代{}-{}版本信息", appName, reportReq.getReportName());
        String requestJson = JSON.toJSONString(reportReq);
        ParameterThreadLocal.setRequestChannel(null);
        httpClientTemplate.doPutJson(generalService.getFullUrl(configs.getJacocoEnv(), String.format(UPDATE_SPRINT_URL, appName)), requestJson, null, null);

    }

    /**
     * 合并多个版本的xml文件
     */
    public void mergeExec(String appName, ReportReq reportReq) {
        log.info("[全量覆盖率]转发{}环境生成应用{}-{}测试报告", configs.getJacocoEnv(), appName, reportReq.getVersions());
        String requestJson = JSON.toJSONString(reportReq);
        ParameterThreadLocal.setRequestChannel(null);
        httpClientTemplate.doPostJson(generalService.getFullUrl(configs.getJacocoEnv(), String.format(GENERATE_MERGE_URL, appName)), requestJson, null, null);
    }


    public List<ApplicationTestReport> getTestReportListForSync(Long id) {
        String result = forwardGetData(id, SYNC_APPLICATION_TEST_REPORT);
        if (StringUtils.isNotBlank(result)) {
            return JSON.parseArray(result, ApplicationTestReport.class);
        }
        return null;
    }

    public List<ApplicationTestReportHtml> getTestReportHtmlListForSync(Long id) {
        String result = forwardGetData(id, SYNC_APPLICATION_TEST_REPORT_HTML);
        if (StringUtils.isNotBlank(result)) {
            return JSON.parseArray(result, ApplicationTestReportHtml.class);
        }
        return null;
    }

    public List<SprintTestReport> getSprintReportListForSync(Long id) {
        String result = forwardGetData(id, SYNC_SPRINT_TEST_REPORT);
        if (StringUtils.isNotBlank(result)) {
            return JSON.parseArray(result, SprintTestReport.class);
        }
        return null;
    }

    public List<CodeIncrementCoverage> getCodeIncrementCoverageListForSync(Long id) {
        String result = forwardGetData(id, SYNC_CODE_INCREMENT_COVERAGE);
        if (StringUtils.isNotBlank(result)) {
            return JSON.parseArray(result, CodeIncrementCoverage.class);
        }
        return null;
    }

    public String forwardGetData(Long id, String url) {
        Map<String, String> parameters = new HashMap<>(2);
        if (null != id) {
            parameters.put("id", id + "");
        }
        ParameterThreadLocal.setRequestChannel(null);
        return httpClientTemplate.doGet(generalService.getFullUrl(configs.getJacocoEnv(), url), parameters, null, null);
    }

}
