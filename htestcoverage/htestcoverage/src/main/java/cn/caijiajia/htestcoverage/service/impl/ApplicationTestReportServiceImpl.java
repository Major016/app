package cn.caijiajia.htestcoverage.service.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.bo.SummaryBo;
import cn.caijiajia.htestcoverage.common.req.ReportReq;
import cn.caijiajia.htestcoverage.common.resp.ApplicationTestReportResp;
import cn.caijiajia.htestcoverage.common.resp.PageResponse;
import cn.caijiajia.htestcoverage.configuration.Configs;
import cn.caijiajia.htestcoverage.constant.CommonConstants;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReport;
import cn.caijiajia.htestcoverage.domain.ApplicationTestReportHtml;
import cn.caijiajia.htestcoverage.enums.ErrorResponseEnum;
import cn.caijiajia.htestcoverage.jacoco.JacocoCollector;
import cn.caijiajia.htestcoverage.jacoco.JacocoService;
import cn.caijiajia.htestcoverage.jacoco.ReportGenerator;
import cn.caijiajia.htestcoverage.mapper.ApplicationTestReportMapper;
import cn.caijiajia.htestcoverage.service.ApplicationTestReportService;
import cn.caijiajia.htestcoverage.service.BettercdsService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jacoco.core.analysis.IBundleCoverage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Service
@Slf4j
public class ApplicationTestReportServiceImpl implements ApplicationTestReportService {
    //
    @Autowired
    private JacocoCollector jacocoCollector;

    @Autowired
    private JacocoService jacocoService;

    @Autowired
    private BettercdsService bettercdsService;

    @Autowired
    private ApplicationTestReportMapper applicationTestReportMapper;

    @Autowired
    private Configs configs;

    private final Lock lock = new ReentrantLock();

//
//    @Autowired
//    private SprintTestReportMapper sprintTestReportMapper;
//
//    @Autowired
//    private GitService gitService;
//
//    @Autowired
//    private CodeIncrementCoverageMapper codeIncrementCoverageMapper;
//
//    private ExecutorService executor = new ThreadPoolExecutor(10, 50, 300, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), new ThreadFactoryBuilder().setNameFormat("test-report-%d").build());
//
//    @Autowired
//    private DistributedLock distributedLock;
//
//    @Autowired
//    private PipelineAppParameterService pipelineAppParameterService;
//
//    /**
//     * 根据应用名查询jacoco app
//     *
//     * @param appName
//     * @return
//     */
//    public JacocoAppResp getJacocoApp(String appName) {
//        JacocoAppResp jacocoAppResp = new JacocoAppResp();
//        JacocoApp jacocoApp = jacocoService.getJacocoByAppName(appName);
//        if (null != jacocoApp) {
//            BeanUtils.copyProperties(jacocoApp, jacocoAppResp);
//        }
//        return jacocoAppResp;
//    }
////
//    /**
//     * 启用禁用应用单测覆盖率
//     *
//     * @param appName
//     * @param operate
//     */
//    public void saveOrUpdateJacocoApp(String appName, boolean operate) {
//        jacocoService.saveOrUpdateJacocoApp(JacocoApp.builder()
//                .appName(appName)
//                .createdBy(ParameterThreadLocal.getName())
//                .updatedBy(ParameterThreadLocal.getName())
//                .jacoco(true == operate ? 1 : 0)
//                .build());
//    }
//

    /**
     * 生成jacoco test report并上传oss
     *
     * @param appName   应用名
     * @param reportReq version
     */
    @Deprecated
    public void generateTestReport(String appName, ReportReq reportReq) {
        String cluster = configs.getCluster();
        String env = configs.getJacocoEnv();
        String reportName = reportReq.getReportName();
        Integer version = bettercdsService.getAppVersion(appName, cluster);
//        if (null == version) {
//            return;
//        }
        //重新生产一下最新的exec
        try {
            log.info("[全量覆盖率]生成明细前先生成exec");
            List<JacocoBo.ApplicationInfo> jacocoAppList = jacocoService.getJacocoAppGroupByClusterAndGroup(1, appName, env);
            generateExec(JacocoBo.builder().jacocoApps(jacocoAppList).computeSummary(false).build());
        } catch (Exception e) {
            log.warn("[全量覆盖率]生成明细前生成exec异常{}", e);
        }

        log.info("[全量覆盖率]generate report {} of {}-{}", reportReq.getReportName(), appName, version);
        String workDir = String.format(JacocoService.JACOCO_TEST_REPORT_WORK_DIR, appName, version);
        String reportDir = jacocoService.getReportDir(workDir);
        // todo：从配置中获取该app的excludeJacocoFiles
//        String excludeJacocoFiles = pipelineAppParameterService.getAppParamValue(appName, "excludeJacocoFiles", null);
        String excludeJacocoFiles = "";
        try {
            lock.lock();
            ReportGenerator reportGenerator = jacocoService.getReportGenerator(appName, version, workDir, reportDir, null, null, excludeJacocoFiles, reportReq.isMerge());
            //生成报告xml和html
            log.info("[全量覆盖率]生成报告xml和html的appName{}", appName);
            IBundleCoverage iBundleCoverage = reportGenerator.create();
            jacocoService.saveAppTestSummary(appName, version + "", iBundleCoverage, reportName, new Timestamp(System.currentTimeMillis()), ParameterThreadLocal.getName());
            jacocoService.saveOrUpdateApplicationTestReportHtml(ApplicationTestReportHtml
                    .builder()
                    .appName(appName)
                    .version(version + "")
                    .htmlCreatedAt(new Timestamp(System.currentTimeMillis()))
                    .build());
            //上传oss测试报告
            jacocoService.batchUploadOss(reportDir, appName, version);
        } catch (Exception e) {
            lock.unlock();
            log.error("[全量覆盖率][APP:{}]-[VERSION:{}] gen test report error.{}", appName, version, e);
            throw new CjjServerException(ErrorResponseEnum.GEN_TEST_REPORT_ERROR.getCode(), ErrorResponseEnum.GEN_TEST_REPORT_ERROR.getMessage());
        } finally {
            //删除当前工作目录
            jacocoService.deleteFile(workDir);
            lock.unlock();
        }
    }

    /**
     * 调用sit环境 生成exec文件
     *
     * @param jacocoBo jacoco对象
     */
    public void generateExec(JacocoBo jacocoBo) throws ExecutionException, InterruptedException, IOException {
        String jacocoEnv = configs.getJacocoEnv();
        //默认cluster是：ali_bj_sit_03
        String cluster = configs.getCluster();

        List<JacocoBo.ApplicationInfo> apps = jacocoBo.getJacocoApps();
        if (apps != null && CollectionUtils.isNotEmpty(apps)) {
            for (JacocoBo.ApplicationInfo app : jacocoBo.getJacocoApps()) {
                if (StringUtils.isBlank(jacocoEnv)) {
                    log.error("[全量覆盖率]请先配置jacoco应用环境");
                    return;
                }
                //检查cluster和version是否指定，不指定使用默认值，并删除存量的exec以便接收新的exec
                if (app.getCluster() == null)
                    app.setCluster(cluster);
                if (app.getVersion() == null) {
                    app.setVersion(bettercdsService.getAppVersion(app.getAppName(), app.getCluster()));
                }
//                jacocoCollector.deleteOldExec(app.getAppName(), app.getVersion());
                jacocoCollector.dumpExec(app);
                if (jacocoBo.isComputeSummary()) {
                    jacocoCollector.generateFullHtmlReport(app.getAppName(), app.getVersion(), jacocoBo.isUploadHtmlToOss(), app.getMerge());
                }
            }
        }
    }

    /**
     * 查询测试报告数据
     *
     * @return
     */
    public PageResponse getApplicationTestReport(String appName, Integer version, Integer pageSize, Integer pageNum) {
        PageHelper.startPage(pageNum, pageSize);
        List<ApplicationTestReport> testReports = applicationTestReportMapper.getLastApplicationTestReportList(appName, 1);
        long total = applicationTestReportMapper.countLastApplicationTestReport(appName, 1);
        List<Object> list = new ArrayList<>();
        for (ApplicationTestReport report : testReports) {
            ApplicationTestReportResp reportResp = new ApplicationTestReportResp();
            BeanUtils.copyProperties(report, reportResp);
            SummaryBo summaryBo = new SummaryBo();
            BeanUtils.copyProperties(report, summaryBo);
            summaryBo = dealSummary(summaryBo);
            BeanUtils.copyProperties(summaryBo, reportResp);
            //格式化为百分数
            reportResp.setIncrementCoverageRatio(percentFormat(report.getIncrementCoverageRatio()));
            list.add(reportResp);
        }
        return PageResponse.builder().data(list).total(total).build();
    }

    public List<String> getApplicationTestVersion(String appName) {
        return applicationTestReportMapper.getAppJacocoVersion(appName);
    }
//
//    /**
//     * 查下sprint测试报告
//     *
//     * @param appName
//     * @param reportName
//     * @param version
//     * @param pageSize
//     * @param pageNum
//     * @return
//     */
//    public PageResponse getSprintTestReport(String appName, String reportName, String type, String version, Long reportId, Integer pageSize, Integer pageNum) {
//        PageHelper.startPage(pageNum, pageSize);
//        List<SprintTestReport> sprintTestReports = sprintTestReportMapper.getLastSprintTestReportList(appName, type, version, reportId, 1);
//        long total = sprintTestReportMapper.countLastSprintTestReportList(appName, type, version, reportId, 1);
//        List<Object> list = new ArrayList<>();
//        for (SprintTestReport report : sprintTestReports) {
//            SprintTestReportResp reportResp = new SprintTestReportResp();
//            BeanUtils.copyProperties(report, reportResp);
//            SummaryBo summaryBo = new SummaryBo();
//            BeanUtils.copyProperties(report, summaryBo);
//            summaryBo = dealSummary(summaryBo);
//            BeanUtils.copyProperties(summaryBo, reportResp);
//            list.add(reportResp);
//        }
//        return PageResponse.builder().data(list).total(total).build();
//    }
//

    /**
     * 处理summary信息
     *
     * @param summaryBo
     * @return
     */
    private SummaryBo dealSummary(SummaryBo summaryBo) {
        summaryBo.setInstructionCounter(calcuPercent(summaryBo.getInstructionCounter()));
        summaryBo.setBranchCounter(calcuPercent(summaryBo.getBranchCounter()));
        summaryBo.setLineCounter(calcuPercent(summaryBo.getLineCounter()));
        summaryBo.setMethodCounter(calcuPercent(summaryBo.getMethodCounter()));
        summaryBo.setComplexityCounter(calcuPercent(summaryBo.getComplexityCounter()));
        summaryBo.setClassCounter(calcuPercent(summaryBo.getClassCounter()));
        return summaryBo;
    }

    /**
     * 计算覆盖率百分比
     *
     * @param counter
     * @return
     */
    private String calcuPercent(String counter) {
        String result = null;
        if (StringUtils.isNotBlank(counter)) {
            int index = counter.indexOf(CommonConstants.SLASH);
            if (index > 0 && index < counter.length()) {
                BigDecimal missed = new BigDecimal(counter.substring(0, index));
                BigDecimal covered = new BigDecimal(counter.substring(index + 1));
                BigDecimal total = missed.add(covered);
                int i = total.compareTo(BigDecimal.ZERO);
                if (i == 0) {
                    result = BigDecimal.ZERO + CommonConstants.PERCENT_SIGN;
                } else {
                    result = covered.divide(total, 4, RoundingMode.HALF_UP)
                            .multiply(new BigDecimal(100))
                            .setScale(2, RoundingMode.HALF_UP) + CommonConstants.PERCENT_SIGN;
                }
            }
        }
        return result;
    }

//    /**
//     * 根据id 删除报告
//     *
//     * @param id
//     */
//    public void deleteById(Long id) {
//        sprintTestReportMapper.updateByPrimaryKey(SprintTestReport.builder().id(id).deleteSign(0).build());
//    }
//
//    /**
//     * 修改sprint 版本信息
//     *
//     * @param appName
//     * @param reportReq
//     */
//    public void updateSprintTestReport(String appName, ReportReq reportReq) {
//        jacocoService.updateAppTestSummary(appName, reportReq.getVersions(), null, reportReq.getReportName(), null, ParameterThreadLocal.getName());
//    }
//

    /**
     * 合并多个版本的exec文件
     */
    public void mergeExec(String appName, ReportReq reportReq) {
//        String reportName = reportReq.getReportName();
//        if (StringUtils.isBlank(reportName)) {
//            throw new CjjClientException(400, 400, "报告名不能为空");
//        }
//        if (StringUtils.isBlank(reportReq.getVersions())) {
//            throw new CjjClientException(400, 400, "版本号不能为空");Ø
//        }
//
//        try {
//            //先初始化一条报告信息
//            jacocoService.saveSprintSummary(appName, reportReq.getVersions(), null, reportName, reportReq.getReportDesc(), ParameterThreadLocal.getName(), reportReq.getType(), reportReq.getReportId());
//            List<Integer> versions = Arrays.asList(reportReq.getVersions().split(",")).stream().map(s -> (Integer.parseInt(s.trim()))).collect(Collectors.toList());
//            String workDir2 = String.format(JacocoService.JACOCO_TEST_REPORT_WORK_DIR2, appName);
//            List<File> execFiles = new ArrayList<>(versions.size());
//            Integer maxVersion = versions.get(0);
//            for (Integer ver : versions) {
//                maxVersion = maxVersion > ver ? maxVersion : ver;
//                String workDir = String.format(JACOCO_TEST_REPORT_WORK_DIR, appName, ver);
//                //下载exec文件
//                String execFileName = jacocoService.downloadExecFileFromOss(appName, ver, workDir);
//                execFiles.add(new File(workDir.concat("/").concat(execFileName)));
//            }
//
//            //异步线程处理
//            executor.execute(new CountSprintSummary(SprintSummaryBo.builder()
//                    .appName(appName)
//                    .versions(reportReq.getVersions())
//                    .classVersion(maxVersion)
//                    .reportName(reportName)
//                    .reportDesc(reportReq.getReportDesc())
//                    .execFiles(execFiles)
//                    .workDir(workDir2)
//                    .operator(ParameterThreadLocal.getName())
//                    .build()));
//        } catch (Exception e) {
//            log.warn("merge应用{}多版本exec异常{}", appName, e);
//        }
    }

    //    /**
//     * 合并多个版本计算sprint的概要信息
//     */
//    public class CountSprintSummary implements Runnable {
//        private SprintSummaryBo sprintSummaryBo;
//
//        CountSprintSummary(SprintSummaryBo sprintSummaryBo) {
//            this.sprintSummaryBo = sprintSummaryBo;
//        }
//
//        @Override
//        public void run() {
//            String workDir = String.format(JACOCO_TEST_REPORT_WORK_DIR, sprintSummaryBo.getAppName(), sprintSummaryBo.getClassVersion());
//            try {
//                distributedLock.tryLock(jacocoService.getDeleteWorkDirLockKey(workDir));
//                log.info("开始处理{}-{}合并请求", sprintSummaryBo.getAppName(), sprintSummaryBo.getReportName());
//                EnvType env = EnvType.getByName(configs.getJacocoEnv());
//
//                //1 合并多个exec文件
//                log.info("1 合并{}多个exec文件", sprintSummaryBo.getExecFiles());
//                ExecFileLoader execFileLoader = loadExecutionData(sprintSummaryBo.getExecFiles());
//                List<File> classFiles = new ArrayList<>();
//                //2 下载对应版本的class文件
//                log.info("2 下载版本{}的class源文件", sprintSummaryBo.getClassVersion());
//                classFiles.add(new File(jacocoService.downloadClasses(EnvType.SIT, sprintSummaryBo.getAppName(), sprintSummaryBo.getClassVersion(), workDir) + "/BOOT-INF/classes"));
////                classFiles.add(new File(jacocoService.downloadSourceCode(env, sprintSummaryBo.getAppName(), sprintSummaryBo.getClassVersion(), workDir)));
//                //3 计算合并summary信息
//                log.info("3 计算合并报告{}summary信息", sprintSummaryBo.getReportName());
//                IBundleCoverage iBundleCoverage = getAnalyze(execFileLoader, classFiles, sprintSummaryBo.getReportName(), sprintSummaryBo.getAppName());
//                //4 保存测试报告信息
//                log.info("4 保存测试报告{}信息", sprintSummaryBo.getReportName());
//                jacocoService.updateSprintSummary(sprintSummaryBo.getAppName(), sprintSummaryBo.getVersions(), iBundleCoverage, sprintSummaryBo.getReportName(), sprintSummaryBo.getReportDesc(), sprintSummaryBo.getOperator());
//            } catch (Exception e) {
//                log.warn("merge应用{}多版本exec异常{}", sprintSummaryBo.getAppName(), e);
//            } finally {
//                jacocoService.deleteFile(workDir);
//                distributedLock.unlock(jacocoService.getDeleteWorkDirLockKey(sprintSummaryBo.getWorkDir()));
//            }
//        }
//    }
//
//    /**
//     * 生成merge summary信息
//     *
//     * @param execFileLoader
//     * @param classFiles
//     * @param reportName
//     * @return
//     * @throws IOException
//     */
//    private IBundleCoverage getAnalyze(ExecFileLoader execFileLoader, List<File> classFiles, String reportName, String appName) throws IOException {
//        String excludeJacocoFiles = pipelineAppParameterService.getAppParamValue(appName, "excludeJacocoFiles", null);
//        final CoverageBuilder builder = new CoverageBuilder();
//        final Analyzer analyzer = new MyAnalyzer(execFileLoader.getExecutionDataStore(), builder, excludeJacocoFiles);
//        for (final File f : classFiles) {
//            analyzer.analyzeAll(f);
//        }
//        return builder.getBundle(reportName);
//    }
//
//
//    /**
//     * 合并多个exec文件
//     *
//     * @param execFiles
//     * @return
//     * @throws IOException
//     */
//    private ExecFileLoader loadExecutionData(List<File> execFiles) throws IOException {
//        final ExecFileLoader loader = new ExecFileLoader();
//        if (execFiles.isEmpty()) {
//            log.info("[WARN] No execution data files provided.");
//        } else {
//            for (final File file : execFiles) {
//                log.info("[INFO] Loading execution data file {}", file.getAbsolutePath());
//                loader.load(file);
//            }
//        }
//        return loader;
//    }
//
    public List<ApplicationTestReport> getTestReportListForSync(Long id) {
        return applicationTestReportMapper.getTestReportListForSync(id);
    }

    public List<ApplicationTestReportHtml> getTestReportHtmlListForSync(Long id) {
        return applicationTestReportMapper.getTestReportHtmlListForSync(id);
    }
//
//    public List<SprintTestReport> getSprintReportListForSync(Long id) {
//        return sprintTestReportMapper.getSprintReportListForSync(id);
//    }
//
//    public List<CodeIncrementCoverage> getCodeIncrementCoverageListForSync(Long id) {
//        Condition<CodeIncrementCoverage> codeIncrementCoverageCondition = new Condition<>(CodeIncrementCoverage.class);
//        codeIncrementCoverageCondition.and().andGreaterThan(CodeIncrementCoverage::getId, id);
//        return codeIncrementCoverageMapper.findAllByCondition(codeIncrementCoverageCondition);
//    }
//

    /**
     * 计算代码增量覆盖
     *
     * @param coverageReport
     * @param gitUrl
     * @param sourceTag
     * @param targetTag
     */
    public Map<String, List<Map<Integer, Boolean>>> calcCodeIncrementCoverage(String appName, File
            coverageReport, String gitUrl, String sourceTag, String targetTag) {
        return null;
//        //key:absoluteFilePath,value:addedLinesNo
//        Map<String, List<Integer>> addedLinesMap = gitService.getIncrementalCode(
//                pipelineAppParameterService.getAppParamGitlabName(appName),
//                pipelineAppParameterService.getGlobalParamRepo(appName),
//                gitUrl,
//                sourceTag,
//                targetTag);
//        //key:sourceFilePath,value:isCoveredMap
//        Map<String, List<Map<Integer, Boolean>>> coverageMap = Maps.newHashMap();
//        if (addedLinesMap != null && !addedLinesMap.isEmpty()) {
//            //解析xml文件
//            JacocoTestXmlBo jacocoTestXmlBo = JacocoCollector.reportXmlToObject(coverageReport);
//            if (jacocoTestXmlBo != null && jacocoTestXmlBo.getReport() != null) {
//                //key:sourceFilePath,value:sourceFileBo
//                Map<String, JacocoSourcefileBo> sourceFileBoMap = groupByPackageSourceFile(jacocoTestXmlBo.getReport().getPackages());
//                //遍历增量代码
//                addedLinesMap.entrySet().stream()
//                        //过滤.java文件
//                        .filter(addedLineEntry -> StringUtils.endsWith(addedLineEntry.getKey(), ".java"))
//                        .forEach((entry) -> {
//                                    //e.g. entry.key = bettercds/src/main/java/cn/caijiajia/oneservices/job/LogMonitorTestJob.java
//                                    //e.g. sourceFilePath cn/caijiajia/oneservices/job/LogMonitorTestJob.java
//                                    String sourceFilePath = StringUtils.substringAfter(entry.getKey(), "/java/");
//                                    JacocoSourcefileBo jacocoSourcefileBo = sourceFileBoMap.get(sourceFilePath);
//                                    //key:lineNo,value:jacocoLineBo
//                                    final Map<Integer, JacocoLineBo> jacocoLineMap = Maps.newHashMap();
//                                    if (jacocoSourcefileBo != null && jacocoSourcefileBo.getLine() != null) {
//                                        //转换为lineNoMap
//                                        jacocoLineMap.putAll(jacocoSourcefileBo.getLine().stream().collect(Collectors.toMap(JacocoLineBo::getNr, Function.identity())));
//                                    }
//                                    List<Map<Integer, Boolean>> coverageMapSingleFile = entry.getValue().stream().map(
//                                            addedLineNo -> {
//                                                //key:lineNo,value:isCovered
//                                                Map<Integer, Boolean> lineCoverageMap = Maps.newHashMap();
//                                                lineCoverageMap.put(addedLineNo, false);
//                                                JacocoLineBo jacocoLineBo = jacocoLineMap.get(addedLineNo);
//                                                if (jacocoLineBo != null) {
//                                                    //指令覆盖率大于0
//                                                    if (jacocoLineBo.getCi() > 0) {
//                                                        lineCoverageMap.put(addedLineNo, true);
//                                                    }
//                                                }
//                                                return lineCoverageMap;
//                                            }
//                                    ).collect(Collectors.toList());
//                                    coverageMap.put(sourceFilePath, coverageMapSingleFile);
//                                }
//                        );
//            }
//        }
//        return coverageMap;
    }

    //    /**
//     * 根据sourceFileName分组
//     *
//     * @param jacocoPackageBoList
//     * @return
//     */
//    private Map<String, JacocoSourcefileBo> groupByPackageSourceFile(List<JacocoPackageBo> jacocoPackageBoList) {
//        Map<String, JacocoSourcefileBo> sourceFileBoMap = Maps.newHashMap();
//        //展开package对象中的全部sourceFile
//        if (jacocoPackageBoList != null) {
//            //遍历package
//            for (JacocoPackageBo jacocoPackageBo : jacocoPackageBoList) {
//                //遍历sourceFile
//                if (jacocoPackageBo.getSourcefile() != null) {
//                    for (JacocoSourcefileBo jacocoSourcefileBo : jacocoPackageBo.getSourcefile()) {
//                        sourceFileBoMap.put(jacocoPackageBo.getName() + "/" + jacocoSourcefileBo.getName(), jacocoSourcefileBo);
//                    }
//                }
//            }
//        }
//        return sourceFileBoMap;
//    }

    /**
     * 格式化为百分数
     */
    public String percentFormat(String origin) {
        try {
            if (StringUtils.isNotBlank(origin)) {
                BigDecimal originDecimal = new BigDecimal(origin);
                return originDecimal.multiply(BigDecimal.valueOf(100L)).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";
            }
        } catch (Exception e) {
            log.warn("[全量覆盖率]百分数格式化异常 - [{}]", origin, e);
        }
        return origin;
    }
}
