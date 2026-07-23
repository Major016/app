package cn.caijiajia.htestcoverage.jacoco;

import cn.caijiajia.bettercds.common.resp.PipelineHistoryResp;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestcoverage.acl.bettercds.impl.BettercdsFeign;
import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.bo.SummaryBo;
import cn.caijiajia.htestcoverage.bo.TestSummaryBo;
import cn.caijiajia.htestcoverage.configuration.Configs;
import cn.caijiajia.htestcoverage.domain.ApplicationDeploymentInfo;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReport;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReportHtml;
import cn.caijiajia.htestcoverage.enums.EnvType;
import cn.caijiajia.htestcoverage.mapper.ApplicationTestReportHtmlMapper;
import cn.caijiajia.htestcoverage.mapper.ApplicationTestReportMapper;
import cn.caijiajia.htestcoverage.service.ApplicationTestReportService;
import cn.caijiajia.htestcoverage.service.ProductService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.core.ZipFile;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.jacoco.core.analysis.IBundleCoverage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import static cn.caijiajia.htestcoverage.enums.ErrorResponseEnum.FILE_OPERATION_ERROR;
import static cn.caijiajia.htestcoverage.enums.ErrorResponseEnum.JACOCO_EXEC_FILE_NOT_FOUND;

/**
 * @author liyuhong
 * @description: jacoco service
 * @date 2020-09-07 17:27
 **/
@Service
@Slf4j
public class JacocoService {

    @Autowired
    private OssService ossService;

    @Autowired
    private ProductService productService;

    @Autowired
    private Configs configs;

    @Autowired
    private BettercdsFeign bettercdsFeign;

    @Autowired
    private ApplicationTestReportMapper applicationTestReportMapper;

    @Autowired
    private ApplicationTestReportHtmlMapper applicationTestReportHtmlMapper;
    @Autowired
    private ApplicationTestReportService applicationTestReportService;

    public static final int DOWNLOAD_CONNECT_TIMEOUT_SECONDS = 180;
    public static final int DOWNLOAD_READ_TIMEOUT_SECONDS = 300;
    public static final String JACOCO_TEST_REPORT_WORK_DIR = "/usr/local/coverage/jacoco/%s/%s";
    //    public static final String JACOCO_TEST_REPORT_WORK_DIR2 = "/usr/local/spring/jacoco/%s";
    public static final String JACOCO_TEST_REPORT_OSS_FOLDER_NAME = "html/%s/%s";
    public static final String OSS_REPORT_FOLDER = "oss://%s/%s";
    public static final String JACOCO_TEST_REPORT_XML_FILE_NAME = "coveragereport.xml";
    //
    public static String DELETE_WORK_DIR_LOCK_PREFIX = "bcds-delete-work-dir-";

    private final Lock lock = new ReentrantLock();


    //
//
//    /**
//     * 新增
//     */
//    public void saveOrUpdateJacocoApp(JacocoApp jacocoApp) {
//        JacocoApp oldJacocoApp = getJacocoByAppName(jacocoApp.getAppName());
//        if (null == oldJacocoApp) {
//            jacocoAppMapper.save(jacocoApp);
//        } else {
//            jacocoApp.setId(oldJacocoApp.getId());
//            jacocoAppMapper.updateByPrimaryKey(jacocoApp);
//        }
//    }
//
//    /**
//     * 查询jacoco app
//     */
//    public JacocoApp getJacocoByAppName(String appName) {
//        Condition<JacocoApp> jacocoAppCondition = new Condition<>(JacocoApp.class);
//        jacocoAppCondition.and().andEqual(JacocoApp::getAppName, appName);
//        return jacocoAppMapper.findOne(jacocoAppCondition);
//    }
//
//    /**
//     * 根据状态获取jacoco应用集合
//     *
//     * @param jacoco
//     * @return
//     */
//    public List<ApplicationDeploymentInfo> getEnableJacocoApp(int jacoco, String appName, String env) {
//        return applicationDeploymentInfoMapper.getJacocoApp(jacoco, appName, env);
//    }
//
//    public List<ApplicationDeploymentInfo> getJacocoAppGroupByVersion(int jacoco, String env) {
//        return applicationDeploymentInfoMapper.getJacocoAppGroupByVersion(jacoco, env);
//    }
//
    public List<JacocoBo.ApplicationInfo> getJacocoAppGroupByClusterAndGroup(int jacoco, String appName, String env) {
        List<PipelineHistoryResp> pipelineHistoryResps = bettercdsFeign.getPipelineHistory(appName, env, null);

        if (CollectionUtils.isNotEmpty(pipelineHistoryResps) && pipelineHistoryResps != null) {
            if (pipelineHistoryResps.get(0).getResult() != "SUCCESS") {
                throw new CjjClientException(400, 400, String.format("当前应用{}在环境{}上最新部署记录未成功，请稍后再试", appName, env));
            }
        } else {
            throw new CjjClientException(400, 400, String.format("无法查询到应用{}在环境{}上的部署记录", appName, env));
        }


        List<ApplicationDeploymentInfo> applicationDeploymentInfoList = new ArrayList<>();
//        applicationDeploymentInfoList.add(deploymentInfo);
//        List<ApplicationDeploymentInfo> applicationDeploymentInfoList = applicationDeploymentInfoMapper.getJacocoAppGroupByClusterAndGroup(jacoco, appName, env);
//        //获取到所有不需要覆盖率处理的应用
//        List<Application> applications = applicationService.getAllNotJacocoApplications();
//        if (CollectionUtils.isNotEmpty(applications) && CollectionUtils.isNotEmpty(applicationDeploymentInfoList)){
//            List<String> apps = applications.stream().map(Application::getAppName).collect(Collectors.toList());
//            //B列表去除A列表已有的数据
//            applicationDeploymentInfoList = applicationDeploymentInfoList.stream().filter(a -> !apps.contains(a.getAppName())).collect(Collectors.toList());
//        }
//
//        if (applicationDeploymentInfoList == null || applicationDeploymentInfoList.isEmpty()) {
//            return new ArrayList<>();
//        }
        return applicationDeploymentInfoList.stream().map(applicationDeploymentInfo -> {
            //部署成功的最大2个版本号的制品
//                    List<ProductResp> top2Products = deploymentHistoryService.getDeploymentHistoryOrderByProductVersionAndLessThanLimit(applicationDeploymentInfo.getAppName(), env, applicationDeploymentInfo.getProductVersion(), 2).stream()
//                            .map(deploymentHistory -> productService.getProduct(deploymentHistory.getAppName(), deploymentHistory.getEnv(), deploymentHistory.getProductVersion()))
//                            .collect(Collectors.toList());
            return JacocoBo.ApplicationInfo.builder().appName(applicationDeploymentInfo.getAppName()).jenkinsBuildNum(applicationDeploymentInfo.getJenkinsBuildNum()).deploymentPipelineCode(applicationDeploymentInfo.getDeploymentPipelineCode()).version(applicationDeploymentInfo.getProductVersion()).productName(applicationDeploymentInfo.getProductName()).cluster(applicationDeploymentInfo.getCluster()).env(applicationDeploymentInfo.getEnv()).build();
        }).collect(Collectors.toList());
    }
//
//    public List<JacocoApp> getEnableJacoco(int jacoco) {
//        Condition<JacocoApp> jacocoAppCondition = new Condition<>(JacocoApp.class);
//        jacocoAppCondition.and().andEqual(JacocoApp::getJacoco, jacoco);
//        return jacocoAppMapper.findAllByCondition(jacocoAppCondition);
//    }
//

    /**
     * 获取report generator
     *
     * @param appName
     * @param version
     * @param workDir
     * @param reportDir
     * @param classFileDir
     * @return
     */
    public ReportGenerator getReportGenerator(String appName, Integer version, String workDir, String reportDir, String sourceCodeDir, String classFileDir, String excludeJacocoFiles, Boolean merge) {
        //reportGenerator.setExcludeJacocoFiles(excludeJacocoFiles);
        EnvType env = EnvType.getByName(configs.getJacocoEnv());
        //下载exec文件
        String execFileName = downloadExecFileFromOss(appName, version, workDir, merge);
        //下载并解压jar
        if (StringUtils.isBlank(sourceCodeDir)) {
            sourceCodeDir = downloadSourceCode(env, appName, version, workDir);
        }
        if (StringUtils.isBlank(classFileDir)) {
            classFileDir = downloadClasses(env, appName, version, workDir);
        }
        //测试报告目录
        return new ReportGenerator(appName.concat("_").concat(version.toString()).concat("_").concat(getZonedDate()), workDir.concat("/").concat(execFileName), classFileDir, sourceCodeDir, reportDir, JACOCO_TEST_REPORT_XML_FILE_NAME, excludeJacocoFiles);
    }

    public static String getZonedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd-HH-mm-ss");
        return formatter.format(ZonedDateTime.now());
    }


    /**
     * 计算exec概要信息
     */
    public class CountTestSummary implements Runnable {
        private TestSummaryBo testSummaryBo;

        CountTestSummary(TestSummaryBo testSummaryBo) {
            this.testSummaryBo = testSummaryBo;
        }

        @Override
        public void run() {
            String appName = testSummaryBo.getAppName();
            Integer version = testSummaryBo.getVersion();
            String reportName = testSummaryBo.getReportName();
            ParameterThreadLocal.setName(testSummaryBo.getCreatedBy());
            String workDir = String.format(JACOCO_TEST_REPORT_WORK_DIR, appName, version);

            //todo： pipelineAppParameterService.getAppParamValue(appName, "excludeJacocoFiles", null);是否改为bcds的接口获取excludeJacocoFiles信息，维持原逻辑
            //String excludeJacocoFiles = pipelineAppParameterService.getAppParamValue(appName, "excludeJacocoFiles", null);
            String excludeJacocoFiles = null;
            log.info("[全量覆盖率]计算应用{}-{}的Summary信息{}", appName, version, workDir);
            try {
                lock.lock();
                String reportDir = getReportDir(workDir);
                ReportGenerator reportGenerator = getReportGenerator(appName, version, workDir, reportDir, null, null, excludeJacocoFiles, testSummaryBo.getMerge());
                log.info("[全量覆盖率]获取到report信息{}", reportDir);
                IBundleCoverage iBundleCoverage = reportGenerator.analyzeStructure();
                //生成xml和html用来计算代码增量测试覆盖率
                reportGenerator.create();
                if (testSummaryBo.getUploadHtmlToOss()) {
                    Timestamp createdAt = new Timestamp(System.currentTimeMillis());
                    saveOrUpdateApplicationTestReportHtml(ApplicationTestReportHtml.builder().appName(appName).version(version + "").htmlCreatedAt(createdAt).build());
                    saveAppTestSummary(appName, version + "", iBundleCoverage, reportName, createdAt, ParameterThreadLocal.getName());
                    //保存html report到oss
                    batchUploadOss(reportDir, appName, version);
                } else {
                    saveAppTestSummary(appName, version + "", iBundleCoverage, reportName, null, ParameterThreadLocal.getName());
                }
                log.info("[全量覆盖率]应用{}-{}的全量覆盖率信息统计完成", appName, version);
            } catch (Exception e) {
                log.warn("[全量覆盖率]生成应用{}-{}Summary异常{}", appName, version, e.getMessage());
            } finally {
                //上传oss的话，删除本地报告
                if (testSummaryBo.getUploadHtmlToOss()) {
                    log.info("[全量覆盖率]删除应用{}-{}处理jacoco运算空间{}", appName, version, workDir);
                    deleteFile(workDir);
                }
                lock.unlock();
            }
        }
    }

    /**
     * 保存测试报告
     *
     * @param appName
     * @param version
     * @param iBundleCoverage
     */
    public void saveAppTestSummary(String appName, String version, IBundleCoverage iBundleCoverage, String reportName, Timestamp htmlCreatedAt, String operator) {
        ApplicationTestReport applicationTestReport = ApplicationTestReport.builder().appName(appName).version(version).reportName(reportName).htmlCreatedAt(htmlCreatedAt).deleteSign(1).createdBy(operator).updatedBy(operator).build();
        SummaryBo jacocoSummary = getSummary(iBundleCoverage);
        if (null != jacocoSummary) {
            BeanUtils.copyProperties(jacocoSummary, applicationTestReport);
        }
        applicationTestReportMapper.save(applicationTestReport);
        //生成增量测试报告
    }

    /**
     * 新增/修改 应用生成明细报告时间表
     */
    public void saveOrUpdateApplicationTestReportHtml(ApplicationTestReportHtml applicationTestReportHtml) {
        ApplicationTestReportHtml oldReportHtml = getReportHtml(applicationTestReportHtml.getAppName(), applicationTestReportHtml.getVersion());
        if (null != oldReportHtml) {
            oldReportHtml.setHtmlCreatedAt(new Timestamp(System.currentTimeMillis()));
            applicationTestReportHtmlMapper.updateByPrimaryKey(oldReportHtml);
        } else {
            applicationTestReportHtmlMapper.save(applicationTestReportHtml);
        }
    }


    //
//    /**
//     * 修改测试报告
//     *
//     * @param appName
//     * @param version
//     * @param iBundleCoverage
//     * @param reportName
//     * @param htmlCreatedAt
//     * @param operator
//     */
//    public void updateAppTestSummary(String appName, String version, IBundleCoverage iBundleCoverage, String reportName, Timestamp htmlCreatedAt, String operator) {
//        ApplicationTestReport applicationTestReport = ApplicationTestReport.builder()
//                .appName(appName)
//                .version(version)
//                .reportName(reportName)
//                .deleteSign(1)
//                .htmlCreatedAt(htmlCreatedAt)
//                .createdBy(operator)
//                .updatedBy(operator)
//                .build();
//        SummaryBo jacocoSummary = getSummary(iBundleCoverage);
//        if (null != jacocoSummary) {
//            BeanUtils.copyProperties(jacocoSummary, applicationTestReport);
//        }
//        ApplicationTestReport oldReport = applicationTestReportMapper.getLastApplicationTestReport(appName, version, 1, getDateStr());
//        applicationTestReport.setId(oldReport.getId());
//        applicationTestReportMapper.updateByPrimaryKey(applicationTestReport);
//    }
//
//    /**
//     * 保存合并报告信息
//     *
//     * @param appName
//     * @param version
//     * @param iBundleCoverage
//     * @param reportName
//     * @param operator
//     */
//    public void saveSprintSummary(String appName, String version, IBundleCoverage iBundleCoverage, String reportName, String reportDesc, String operator, String type, Long reportId) {
//        SprintTestReport sprintTestReport = SprintTestReport.builder()
//                .appName(appName)
//                .version(version)
//                .reportName(reportName)
//                .reportDesc(reportDesc)
//                .deleteSign(1)
//                .createdBy(operator)
//                .updatedBy(operator)
//                .type(type)
//                .reportId(reportId)
//                .build();
//        SummaryBo sprintSummary = getSummary(iBundleCoverage);
//        if (null != sprintSummary) {
//            BeanUtils.copyProperties(sprintSummary, sprintTestReport);
//        }
//        sprintTestReportMapper.save(sprintTestReport);
//    }
//
//    /**
//     * 修改合并报告信息
//     *
//     * @param appName
//     * @param version
//     * @param iBundleCoverage
//     * @param reportName
//     * @param operator
//     */
//    public void updateSprintSummary(String appName, String version, IBundleCoverage iBundleCoverage, String reportName, String reportDesc, String operator) {
//        SprintTestReport sprintTestReport = SprintTestReport.builder()
//                .appName(appName)
//                .version(version)
//                .reportName(reportName)
//                .reportDesc(reportDesc)
//                .deleteSign(1)
//                .createdBy(operator)
//                .updatedBy(operator)
//                .build();
//        SummaryBo sprintSummary = getSummary(iBundleCoverage);
//        if (null != sprintSummary) {
//            BeanUtils.copyProperties(sprintSummary, sprintTestReport);
//        }
//
//        SprintTestReport oldReport = sprintTestReportMapper.getLastSprintTestReport(sprintTestReport.getAppName(), sprintTestReport.getReportName(), 1, getDateStr());
//        sprintTestReport.setId(oldReport.getId());
//        sprintTestReportMapper.updateByPrimaryKey(sprintTestReport);
//    }
//
//
    public SummaryBo getSummary(IBundleCoverage iBundleCoverage) {
        if (null != iBundleCoverage) {
            return SummaryBo.builder().instructionCounter(null != iBundleCoverage.getInstructionCounter() ? iBundleCoverage.getInstructionCounter().getMissedCount() + "/" + iBundleCoverage.getInstructionCounter().getCoveredCount() : "").branchCounter(null != iBundleCoverage.getBranchCounter() ? iBundleCoverage.getBranchCounter().getMissedCount() + "/" + iBundleCoverage.getBranchCounter().getCoveredCount() : "").complexityCounter(null != iBundleCoverage.getComplexityCounter() ? iBundleCoverage.getComplexityCounter().getMissedCount() + "/" + iBundleCoverage.getComplexityCounter().getCoveredCount() : "").lineCounter(null != iBundleCoverage.getLineCounter() ? iBundleCoverage.getLineCounter().getMissedCount() + "/" + iBundleCoverage.getLineCounter().getCoveredCount() : "").methodCounter(null != iBundleCoverage.getMethodCounter() ? iBundleCoverage.getMethodCounter().getMissedCount() + "/" + iBundleCoverage.getMethodCounter().getCoveredCount() : "").classCounter(null != iBundleCoverage.getClassCounter() ? iBundleCoverage.getClassCounter().getMissedCount() + "/" + iBundleCoverage.getClassCounter().getCoveredCount() : "").build();
        }
        return null;
    }


    public ApplicationTestReportHtml getReportHtml(String appName, String version) {
        Condition<ApplicationTestReportHtml> htmlCondition = new Condition<>(ApplicationTestReportHtml.class);
        htmlCondition.and().andEqual(ApplicationTestReportHtml::getAppName, appName).andEqual(ApplicationTestReportHtml::getVersion, version);
        return applicationTestReportHtmlMapper.findOne(htmlCondition);
    }

    /**
     * 下载并解压class jar
     *
     * @param env
     * @param appName
     * @param version
     * @param workDir
     * @return
     */
    public String downloadClasses(EnvType env, String appName, Integer version, String workDir) {
        String classJarName = downloadJar(env, appName, version, workDir);
        String destDir = workDir.concat("/target");
        createDir(destDir);
        extractPackFile(workDir.concat("/").concat(classJarName), destDir);
        return destDir;
    }

    /**
     * 下载并解压sources jar
     *
     * @param env
     * @param appName
     * @param version
     * @param workDir
     * @return
     */
    public String downloadSourceCode(EnvType env, String appName, Integer version, String workDir) {
        String sourceCodeJarName = downloadSourceCodeJar(env, appName, version, workDir);
        String destDir = workDir.concat("/sources");
        createDir(destDir);
        extractPackFile(workDir.concat("/").concat(sourceCodeJarName), destDir);
        return destDir;
    }

    /**
     * 从URL下载sourceCode jar到本地
     *
     * @param env
     * @param appName
     * @param version
     * @param fileDir
     * @return 文件名
     */
    public String downloadSourceCodeJar(EnvType env, String appName, Integer version, String fileDir) {
        //获取下载URL
        String url = productService.getProductDownloadUrl(EnvType.getByName(env.getName()).getProductPrefix(), appName, version);
        return downloadFromUrl(StringUtils.replace(url, ".jar", "-sources.jar"), fileDir);
    }

    /**
     * 批量上传文件到oss
     *
     * @param reportDir
     */
    public String batchUploadOss(String reportDir, String appName, Integer version) {
        String ossFolderName = String.format(JACOCO_TEST_REPORT_OSS_FOLDER_NAME, appName, version);
        Collection<File> files = FileUtils.listFiles(new File(reportDir), null, true);
        files.forEach(file -> {
            String filePath = StringUtils.join(ossFolderName, getFileRelativeParentPath(file, reportDir));
            try {
                if (!ossService.uploadFile(configs.getOssBucketName(), filePath, file)) {
                    log.error("[全量覆盖率][OSS-FOLDER:{}]-[KEY:{}]-[DIR:{}] upload file to oss failed.", filePath, file.getName(), file.getAbsolutePath());
                }
            } catch (Exception e) {
                log.error("[全量覆盖率][OSS-FOLDER:{}]-[KEY:{}]-[DIR:{}] upload file to oss error.{}", filePath, file.getName(), file.getAbsolutePath(), e);
                throw new CjjServerException(FILE_OPERATION_ERROR.getCode(), FILE_OPERATION_ERROR.getMessage());
            }
        });
        ///oss://lattebank-htestcoverage-sit
        return String.format(OSS_REPORT_FOLDER, configs.getOssBucketName(), ossFolderName);
    }

    /**
     * 从oss下载jacoco exec file到本地
     *
     * @param appName
     * @param productVersion
     * @return 文件名
     */
    public String downloadExecFileFromOss(String appName, Integer productVersion, String fileDir, Boolean merge) {
        String execFileKey;
        if (merge) {
            execFileKey = JacocoCollector.getOssMergeFileName(appName);
        } else execFileKey = JacocoCollector.getOssExecFileName(appName, productVersion);
        if (!ossService.doesObjectExist(configs.getOssBucketName(), execFileKey)) {
            throw new CjjException(HttpStatus.NOT_FOUND.value(), JACOCO_EXEC_FILE_NOT_FOUND.getCode(), JACOCO_EXEC_FILE_NOT_FOUND.getMessage());
        }
        //截取文件名
        String fileName = StringUtils.substringAfterLast(execFileKey, "/");
        //创建目录
        createDir(fileDir);
        String file = fileDir.concat("/").concat(fileName);
        try {
            //读取oss中到exec文件写入file
            FileUtils.copyInputStreamToFile(ossService.downloadFile(configs.getOssBucketName(), execFileKey), new File(file));
        } catch (Exception e) {
            log.error("[全量覆盖率][BUCKET:{}]-[KEY:{}]-[DIR:{}] download exec file failed.{}", configs.getOssBucketName(), execFileKey, file, e);
            throw new CjjServerException(FILE_OPERATION_ERROR.getCode(), FILE_OPERATION_ERROR.getMessage());
        }
        return fileName;
    }

    /**
     * 下载URL
     *
     * @param url
     * @param fileDir
     * @return 文件名称
     */
    public String downloadFromUrl(String url, String fileDir) {
        //截取文件名
        String fileName = StringUtils.substringAfterLast(url, "/");
        //创建目录
        createDir(fileDir);
        String file = fileDir.concat("/").concat(fileName);
        log.info("[全量覆盖率]开始下载文件：" + file);
        try {
            if (new File(file).exists()) {
                log.info("[全量覆盖率]文件存在，使用存量文件：" + file);
                return fileName;
            }
            //下载文件到本地
            FileUtils.copyURLToFile(new URL(url), new File(file), DOWNLOAD_CONNECT_TIMEOUT_SECONDS * 1000, DOWNLOAD_READ_TIMEOUT_SECONDS * 1000);
        } catch (Exception e) {
            log.error("[全量覆盖率][URL:{}]-[DIR:{}] download jar failed.", url, file, e);
            throw new CjjServerException(FILE_OPERATION_ERROR.getCode(), FILE_OPERATION_ERROR.getMessage());
        }
        return fileName;
    }

    /**
     * 从URL下载class jar到本地
     *
     * @param env
     * @param appName
     * @param version
     * @param fileDir
     * @return 文件名
     */
    public String downloadJar(EnvType env, String appName, Integer version, String fileDir) {
        //获取下载URL
        String url = productService.getProductDownloadUrl(env.getProductPrefix(), appName, version);
        return downloadFromUrl(url, fileDir);
    }

    /**
     * 删除文件
     *
     * @param workDir
     */
    public void deleteFile(String workDir) {
        try {
            FileUtils.deleteDirectory(new File(workDir));
        } catch (IOException e) {
            log.error("[全量覆盖率][DIR:{}] delete error", workDir, e);
        }
    }

    /**
     * 创建报告目录
     *
     * @param workDir
     * @return
     */
    public String getReportDir(String workDir) {
        String reportDir = workDir.concat("/").concat("report");
        createDir(reportDir);
        return reportDir;
    }

    /**
     * 创建目录
     *
     * @param fileDir
     */
    public void createDir(String fileDir) {
        File file = new File(fileDir);
        if (file.exists() && !file.isDirectory()) {
            throw new CjjServerException(FILE_OPERATION_ERROR.getCode(), String.format(" %s :is not a directory", fileDir));
        }
        file.mkdirs();
    }

    /**
     * 解压压缩包
     *
     * @param packFile 压缩包文件
     * @param destDir  目标目录
     */
    public void extractPackFile(String packFile, String destDir) {
        try {
            //unzip
            ZipFile zipFile = new ZipFile(packFile);
            log.info("[全量覆盖率]开始解压缩文件{}--->{}", packFile, destDir);
            deleteFile(destDir);
            zipFile.extractAll(destDir);
        } catch (Exception e) {
            log.error("[全覆盖率]extract [{}]->[{}] failed.", packFile, destDir, e);
            throw new CjjServerException(FILE_OPERATION_ERROR.getCode(), FILE_OPERATION_ERROR.getMessage());
        }
    }

    /**
     * 获取文件的父相对路径
     *
     * @return
     * @Param absolutePath 绝对路径
     */
    private String getFileRelativeParentPath(File file, String workDir) {
        return StringUtils.substringAfter(file.getParentFile().getAbsolutePath(), workDir);
    }

    private static String getDateStr() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return formatter.format(ZonedDateTime.now());
    }

    /**
     * 获取删除工作空间锁的key
     */
    public String getDeleteWorkDirLockKey(String workDir) {
        return StringUtils.join(DELETE_WORK_DIR_LOCK_PREFIX, workDir);
    }
//
//}
}
