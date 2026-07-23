package cn.caijiajia.htestcoverage.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.htestcoverage.bo.AppIncrementalBo;
import cn.caijiajia.htestcoverage.bo.ClassIncrementalBo;
import cn.caijiajia.htestcoverage.bo.IncrementalReportBo;
import cn.caijiajia.htestcoverage.bo.JacocoBo;
import cn.caijiajia.htestcoverage.common.enums.IncrementalReportStatus;
import cn.caijiajia.htestcoverage.common.req.IncrementalCoverageReq;
import cn.caijiajia.htestcoverage.common.req.QueryIncrementalDetailReq;
import cn.caijiajia.htestcoverage.common.resp.CommonResp;
import cn.caijiajia.htestcoverage.common.resp.IncrementalReportResp;
import cn.caijiajia.htestcoverage.configuration.Configs;
import cn.caijiajia.htestcoverage.domain.IncrementalReportAppDetail;
import cn.caijiajia.htestcoverage.domain.IncrementalReportRequest;
import cn.caijiajia.htestcoverage.enums.ErrorResponseEnum;
import cn.caijiajia.htestcoverage.git.GitHelper;
import cn.caijiajia.htestcoverage.mapper.IncrementalReportAppDetailMapper;
import cn.caijiajia.htestcoverage.mapper.IncrementalReportRequestMapper;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.Edit;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.caijiajia.htestcoverage.enums.ErrorResponseEnum.FILE_OPERATION_ERROR;

@Service
@Slf4j
public class IncrementalCoverageService {
    @Autowired
    GitHelper gitHelper;

    @Autowired
    private OssService ossService;

    @Autowired
    private GeneralService generalService;

    @Autowired
    private ApplicationTestReportService applicationTestReportService;

    @Autowired
    private IncrementalReportRequestMapper incrementalReportRequestMapper;

    @Autowired
    private IncrementalReportAppDetailMapper incrementalReportAppDetailMapper;

    @Autowired
    private Configs configs;

    public CommonResp<IncrementalCoverageReq> generateReport(IncrementalCoverageReq req) {
        //幂等校验，覆盖率任务落数据库INIT状态
        Long reportId = saveIncrementalReportRequest(req);
        // multi-thread 收集各个应用的数据
        CompletableFuture.runAsync(() -> {
            // 异步对每个 App 进行操作，并生成 ReportBo 对象
            List<CompletableFuture<AppIncrementalBo>> reportFutures = new ArrayList<>();
            for (IncrementalCoverageReq.AppIncrementalItem appItem : req.getAppIncrementalItemList()) {
                CompletableFuture<AppIncrementalBo> reportFuture = CompletableFuture.supplyAsync(() -> {
                    // 在这里对每个 App 进行异步操作，生成 ReportBo 对象
                    return generateIncrementalReport(appItem, reportId);
                });
                reportFutures.add(reportFuture);
            }
            // 等待所有异步操作完成，并收集结果
            CompletableFuture<Void> allOf = CompletableFuture.allOf(reportFutures.toArray(new CompletableFuture[0]));
            // 在所有异步操作完成后执行的操作
            allOf.thenRun(() -> {
                // 收集所有 ReportBo 对象
                List<AppIncrementalBo> appIncrementalBos = reportFutures.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toList());

                // 使用收集到的 ReportBo 对象生成 HTML 报告
                try {
                    generateIndexReport(req, appIncrementalBos, reportId);
                    incrementalReportRequestMapper.updateByPrimaryKey(IncrementalReportRequest.builder().id(reportId).status(IncrementalReportStatus.SUCCESS).build());
                } catch (IOException | TemplateException e) {
                    incrementalReportRequestMapper.updateByPrimaryKey(IncrementalReportRequest.builder().id(reportId).status(IncrementalReportStatus.FAIL).build());
                }
                log.info("[增量覆盖率]reportId:{}统计完成", reportId);
            });
        });
        return CommonResp.success(req, "增量覆盖率开始生成报告，请稍后查询， reportID:" + reportId);
    }

    private AppIncrementalBo generateIncrementalReport(IncrementalCoverageReq.AppIncrementalItem appNeedToStatic, Long reportId) {
        AppIncrementalBo appIncrementalBo = new AppIncrementalBo();
        BeanUtils.copyProperties(appNeedToStatic, appIncrementalBo);

        //保存数据库并做幂等控制，该应用有未完成的任务，暂停本次统计；
        IncrementalReportAppDetail detail = saveIncrementalAppDetail(appNeedToStatic, reportId);
        if (detail.getStatus() != IncrementalReportStatus.PROCESSING) {
            appIncrementalBo.setStatus(false);
            appIncrementalBo.setStatusDesc("存在进行中的任务，请等待前序任务完成，或者手动终止前序任务后重试");
            return appIncrementalBo;
        }
        //开始计算增量详情数据；
        String appName = appNeedToStatic.getAppName();
        String version = appNeedToStatic.getVersion();
        String newCommit = appNeedToStatic.getGitTags();
        String oldCommit = appNeedToStatic.getOldCommit();
        try {
            //重新获取最新的全量覆盖率
            generateLatestFullCoverage(appName, appNeedToStatic.merge);
            //重新拉取最新git库
            Git git = gitHelper.reClone(appNeedToStatic.getGitUrl(), appName);
            //切换到当前代处理tag；
            git.checkout().setName(appNeedToStatic.getGitTags()).call();
            //确认baseline的commitId；
            if ("merge_base".equals(appNeedToStatic.getOldCommit())) {
                oldCommit = gitHelper.mergeBase(git, newCommit, "origin/master");
            } else if ("master".equals(appNeedToStatic.getOldCommit())) {
                oldCommit = gitHelper.revParse(git, "origin/master");
            } else {
                //oldCommit当tag/commit处理
                oldCommit = gitHelper.getCommitFromTag(git, oldCommit);
            }
            //新commit转化为baseline；
            newCommit = gitHelper.getCommitFromTag(git, newCommit);
            List<DiffEntry> difflist = gitHelper.saveDiffToFile(git, oldCommit, newCommit);
            //按改动范围重新渲染html结果文件
            List<ClassIncrementalBo> reports = renderHtmlViaDiff(appName, version, git, difflist, reportId);
            Integer coverageRate = 0;
            if (sumLines(reports, ClassIncrementalBo::getEffectChanges) != 0) {
                coverageRate = sumLines(reports, ClassIncrementalBo::getCoveredChanges) * 100 / sumLines(reports, ClassIncrementalBo::getEffectChanges);
            }
            //app覆盖率信息加入report
            appIncrementalBo.setOldCommit(appNeedToStatic.getOldCommit() + "(" + oldCommit + ")");
            appIncrementalBo.setNewCommit(appNeedToStatic.getGitTags() + "(" + newCommit + ")");
            appIncrementalBo.setTotalLines(sumLines(reports, ClassIncrementalBo::getTotalLines));
            appIncrementalBo.setTotalChanges(sumLines(reports, ClassIncrementalBo::getTotalChanges));
            appIncrementalBo.setEffectChanges(sumLines(reports, ClassIncrementalBo::getEffectChanges));
            appIncrementalBo.setCoveredChanges(sumLines(reports, ClassIncrementalBo::getCoveredChanges));
            appIncrementalBo.setMissedChanges(sumLines(reports, ClassIncrementalBo::getMissedChanges));
            appIncrementalBo.setCoveredRate(coverageRate);
            appIncrementalBo.setClassIncrementalBoList(reports);
            //update app record to success;
            incrementalReportAppDetailMapper.updateByPrimaryKey(IncrementalReportAppDetail.builder()
                    .id(detail.getId())
                    .totalChanges(appIncrementalBo.getTotalChanges())
                    .totalLines(appIncrementalBo.getTotalLines())
                    .effectChanges(appIncrementalBo.getEffectChanges())
                    .coveredChanges(appIncrementalBo.getCoveredChanges())
                    .missedChanges(appIncrementalBo.getMissedChanges())
                    .coveredRate(appIncrementalBo.getCoveredRate())
                    .status(IncrementalReportStatus.SUCCESS)
                    .build());
            return appIncrementalBo;
        } catch (Exception e) {
            //update app record to fail
            incrementalReportAppDetailMapper.updateByPrimaryKey(IncrementalReportAppDetail.builder().id(detail.getId()).status(IncrementalReportStatus.FAIL).build());
            incrementalReportRequestMapper.updateByPrimaryKey(IncrementalReportRequest.builder().id(reportId).status(IncrementalReportStatus.FAIL).build());
            log.error("[增量覆盖率]计算应用:{}+版本:{}的增量覆盖率信息失败", appName, version, e);
            return null;
        }
    }

    public void batchUploadOss(File dir, Long requestId) throws IOException {
        String ossFolderName = String.format(configs.getIncrementalOssReportFolder(), requestId);
        Collection<File> files = FileUtils.listFiles(dir, null, true);
        files.forEach(
                file -> {
                    String filePath = StringUtils.join(ossFolderName, StringUtils.substringAfter(file.getParentFile().getAbsolutePath(), dir.getAbsolutePath()));
                    try {
                        if (!ossService.uploadFile(configs.getOssBucketName(), filePath, file)) {
                            log.error("[增量覆盖率][OSS-FOLDER:{}]-[KEY:{}]-[DIR:{}] upload file to oss failed.", filePath, file.getName(), file.getAbsolutePath());
                        }
                    } catch (Exception e) {
                        log.error("[增量覆盖率][OSS-FOLDER:{}]-[KEY:{}]-[DIR:{}] upload file to oss error.{}", filePath, file.getName(), file.getAbsolutePath(), e);
                        throw new CjjServerException(FILE_OPERATION_ERROR.getCode(), FILE_OPERATION_ERROR.getMessage());
                    }
                }
        );
        generalService.copyJacocoResource(requestId.toString());
        FileUtils.deleteDirectory(new File(String.format(configs.getIncrementalLocalFolder(), requestId)));
    }

    private Long saveIncrementalReportRequest(IncrementalCoverageReq req) {
        //检查是否有在途任务
        if (checkInProgressReportTask(req) != null)
            throw new CjjException(HttpStatus.NOT_FOUND.value(), ErrorResponseEnum.INCREMENTAL_DUPLICATE_TASK.getCode(), ErrorResponseEnum.INCREMENTAL_DUPLICATE_TASK.getMessage());
        Pattern pattern = Pattern.compile("\\bREQ-(\\d+)\\b");
        Matcher matcher = pattern.matcher(req.getJiraRequest());
        String jiraRequest = null;
        if (matcher.find()) {
            jiraRequest = matcher.group(1);
        }
        IncrementalReportRequest request = IncrementalReportRequest.builder()
                .jiraRequest(jiraRequest)
                .jiraDesc(req.getJiraRequest())
                .status(IncrementalReportStatus.INIT)
                .updatedBy(req.getCreatedBy())
                .createdBy(req.getCreatedBy())
                .requestJson(req.toString())
                .build();
        incrementalReportRequestMapper.save(request);
        return request.getId();
    }

    /**
     * 保存增量覆盖率待统计应用任务，
     *
     * @param appDetail
     * @param requestId 增量统计任务的ID， incremental_report_request表PK
     * @return ；
     */
    private IncrementalReportAppDetail saveIncrementalAppDetail(IncrementalCoverageReq.AppIncrementalItem appDetail, Long requestId) {
        IncrementalReportAppDetail detail = IncrementalReportAppDetail.builder()
                .requestId(requestId)
                .appName(appDetail.getAppName())
                .version(appDetail.getVersion())
                .status(IncrementalReportStatus.PROCESSING)
                .oldCommit(appDetail.getOldCommit())
                .newCommit(appDetail.getGitTags())
                .merge(appDetail.getMerge())
                .updatedBy("sys")
                .createdBy("sys")
                .build();
        if (checkInProgressAppTask(appDetail.getAppName()) != null) {
            detail.setStatus(IncrementalReportStatus.FAIL);
        }
        incrementalReportAppDetailMapper.save(detail);
        return detail;
    }


    private IncrementalReportRequest checkInProgressReportTask(IncrementalCoverageReq req) {
        Condition<IncrementalReportRequest> condition = new Condition<>(IncrementalReportRequest.class);
        condition.and().andEqual(IncrementalReportRequest::getRequestJson, req.toString());
        condition.and().andIn(IncrementalReportRequest::getStatus, Lists.newArrayList(IncrementalReportStatus.INIT, IncrementalReportStatus.PROCESSING));
        return incrementalReportRequestMapper.findOne(condition);
    }


    private IncrementalReportAppDetail checkInProgressAppTask(String appName) {
        Condition<IncrementalReportAppDetail> condition = new Condition<>(IncrementalReportAppDetail.class);
        condition.and().andEqual(IncrementalReportAppDetail::getAppName, appName);
        condition.and().andIn(IncrementalReportAppDetail::getStatus, Lists.newArrayList(IncrementalReportStatus.INIT, IncrementalReportStatus.PROCESSING));
        return incrementalReportAppDetailMapper.findOne(condition);
    }


    private void generateLatestFullCoverage(String appName, Boolean merge) throws ExecutionException, InterruptedException, IOException {
        List<JacocoBo.ApplicationInfo> jacocoApps = new ArrayList<>();
        jacocoApps.add(JacocoBo.ApplicationInfo.builder().appName(appName).merge(merge).build());
        applicationTestReportService.generateExec(JacocoBo.builder()
                .jacocoApps(jacocoApps)
                .computeSummary(true)
                .uploadHtmlToOss(false)
                .build());
    }


    public List<ClassIncrementalBo> renderHtmlViaDiff(String appName, String version, Git git, List<DiffEntry> diffEntryList, Long requestId) throws IOException {
        //初始化结果html文件夹thr
        File reportFolder = initReportFolder(requestId, appName);
        //逐个处理每个diff，保存增量结果到html报告中
        List<ClassIncrementalBo> reports = new ArrayList<>();
        for (DiffEntry diffEntry : diffEntryList) {
            File javaSourceFile = new File(String.format(configs.getGitLocalDir(), appName).concat(diffEntry.getNewPath()));
            //只寻找/src/main/java/下的class文件，其他diff抛弃
            String className = convertGitPathToJacocoPath(diffEntry.getNewPath());
            if (className == null) {
                continue;
            }
            String jacocoSourcePath = String.format(configs.getJacocoReportLocalFolder(), appName, version).concat(className).concat(".html");
            ClassIncrementalBo classIncrementalBo = new ClassIncrementalBo();
            classIncrementalBo.setClassName(className);
            //读取源文件总行数；
            try {
                File jacocoHtmlFile = new File(jacocoSourcePath);
                classIncrementalBo.setSourceHtml(jacocoHtmlFile);
                classIncrementalBo.setTotalLines(FileUtils.readLines(javaSourceFile).size());
                if (jacocoHtmlFile.exists()) {
                    File incrementalHtmlReport = copySourceJacocoFileToIncrementalFolder(jacocoHtmlFile, reportFolder);
                    List<Edit> edits = gitHelper.getEditRange(git, diffEntry);
                    //重新染色并保存结果文件
                    render(edits, incrementalHtmlReport, classIncrementalBo);
                    classIncrementalBo.setStatus(true);
                } else {
                    //找不到jacoco全量覆盖率结果，目前只能把该class文件的统计设置为false
                    List<Edit> edits = gitHelper.getEditRange(git, diffEntry);
                    //todo， 无全量覆盖率的文件，读取edits，补充changelines数量；
                    int totalChanges = 0;
                    for (Edit edit : edits)
                        totalChanges = totalChanges + (edit.getEndB() - edit.getBeginB());
                    classIncrementalBo.setTotalChanges(totalChanges);
                    classIncrementalBo.setStatus(false);
                }
            } catch (Exception e) {
                log.error("[增量覆盖率]处理jacoco结果文件失败java：{}，jacoco：{}", javaSourceFile, jacocoSourcePath, e);
                classIncrementalBo.setStatus(false);
                continue;
            }
            //处理完的class加入report等待制作index页面
            reports.add(classIncrementalBo);
        }
        return reports;
    }

    //修改为request入入参
    private void generateIndexReport(IncrementalCoverageReq req, List<AppIncrementalBo> appIncrementalBoList, Long requestId) throws IOException, TemplateException {
        IncrementalReportBo reportBo = IncrementalReportBo.builder()
                .jiraRequest(req.getJiraRequest())
                .createdBy(req.getCreatedBy())
                .createdAt(LocalDateTime.now().toString())
                .appIncrementalBoList(appIncrementalBoList).build();
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_30);
        cfg.setDefaultEncoding("UTF-8");
        try {
            initTemplateFolder();
            cfg.setDirectoryForTemplateLoading(new File(configs.getIncrementalIndexTemplateFolder()));
            Template template = cfg.getTemplate("incremental_coverage_report.html");
            FileWriter fileWriter = new FileWriter(String.format(configs.getIncrementalLocalFolder(), requestId).concat("/index.html"));
            template.process(reportBo, fileWriter);
            fileWriter.close();
        } catch (IOException | TemplateException e) {
            log.error("[增量覆盖率]渲染模型失败，{}-{}", req.getJiraRequest(), req.getCreatedBy(), e);
            throw e;
        }
        //上传结果到oss文件夹，以便ngnix对外提供浏览服务
        batchUploadOss(new File(String.format(configs.getIncrementalLocalFolder(), requestId)), requestId);
    }

    /**
     * 如果本地没有index.html模版，从oss上拉一份到本地，供后续渲染使用；
     */
    private void initTemplateFolder() {
        if (!Files.exists(Paths.get(configs.getIncrementalIndexTemplateFolder()))) {
            generalService.downlownTemplate(new File(configs.getIncrementalIndexTemplateFolder()));//            ossService.downloadFile(configs.getOssBucketName(),"template","incremental_coverage_report.html");
        }
    }

    /**
     * 如果覆盖率源文件存在，复制一份到增量覆盖率文件夹供后续渲染处理
     *
     * @param sourceJacocoFile 全量覆盖率文件
     * @param reportFolder     增量覆盖率报告文件夹
     * @return
     */
    private File copySourceJacocoFileToIncrementalFolder(File sourceJacocoFile, File reportFolder) {
        if (!sourceJacocoFile.exists() || !sourceJacocoFile.isFile()) {
            throw new IllegalArgumentException("Source Jacoco file does not exist or is not a file.");
        }
        try {
            FileUtils.copyFileToDirectory(sourceJacocoFile, reportFolder);
        } catch (IOException e) {
            log.error("[增量覆盖率]复制源jacoco结果文件到增量覆盖率结果文件夹失败：源文件{}", sourceJacocoFile.getAbsolutePath(), e);
        }
        return new File(reportFolder, sourceJacocoFile.getName());
    }

    private void render(List<Edit> edits, File incrementalHtmlReport, ClassIncrementalBo reportBo) throws IOException {
        try {
            //准备增量覆盖率统计数据
            Integer totalChangedLines = 0, effectLines = 0, coveredLines = 0, missedLines = 0;
            //读取并修改覆盖率html
            int cursor = 1;
            Document doc = Jsoup.parse(incrementalHtmlReport, "UTF-8");
            Element targetElement = null;
            for (Edit edit : edits) {
                if (cursor < edit.getBeginB()) {
                    for (; cursor <= edit.getBeginB(); cursor++) {
                        //清空html中cursor到beginB到所有染色bi
                        targetElement = doc.getElementById("L" + cursor);
                        if (targetElement != null) {
                            targetElement.removeAttr("class");
                        }
                    }
                }
                //处理并统计新文件BeginB到EndB之间的数据
                for (; cursor <= edit.getEndB(); cursor++) {
                    totalChangedLines += 1;
                    //读取html到id = LN[i],获得其class信息，
                    targetElement = doc.getElementById("L" + cursor);
                    if (targetElement != null) {
                        effectLines += 1;
                        String classVaLue = targetElement.attr("class");
                        if (classVaLue.contains("nc")) missedLines += 1;
                        if (classVaLue.contains("fc") || classVaLue.contains("pc")) coveredLines += 1;
                        targetElement.addClass("add");
                    }
                }
            }
            //edit后都剩余行都清除记录；
            for (; cursor < reportBo.getTotalLines(); cursor++) {
                targetElement = doc.getElementById("L" + cursor);
                if (targetElement != null) {
                    targetElement.removeAttr("class");
                }
            }
            //
            Element fullCodeElement = doc.select("pre.source.lang-java.linenums").get(0);
            String[] codeLines = fullCodeElement.html().split("\\r?\\n");
            //按diff添加+号
            for (Edit edit : edits) {
                for (int i = edit.getBeginB(); i < edit.getEndB(); i++) {
//                   codeLines[i] = Jsoup.parseBodyFragment(codeLines[i]).addClass("add").toString();
                    if (codeLines[i].equals(""))
                        //空行的话，背景图无法展示，给2个空格，这个方法不是很完美，可以改为增加span的固定宽度，后续调整
                        codeLines[i] = "<span class = \"add\">  " + codeLines[i] + "</span>";
                    else codeLines[i] = "<span class = \"add\">" + codeLines[i] + "</span>";
                }
            }
            //带加号的内容写会代码分段
            fullCodeElement.html(String.join("\n", codeLines));

            // 保存修改后的HTML文件
            doc.outputSettings().prettyPrint(true);
            doc.outputSettings().charset("UTF-8");
            doc.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
            doc.outputSettings().escapeMode(org.jsoup.nodes.Entities.EscapeMode.xhtml);
            doc.outputSettings().indentAmount(4);
            doc.outputSettings().charset("UTF-8");
            // 将HTML写回到文件中
            FileWriter writer = new FileWriter(incrementalHtmlReport);
            writer.write(doc.outerHtml());
            writer.close();

            //回填结果
            reportBo.setCoveredChanges(coveredLines);
            reportBo.setEffectChanges(effectLines);
            reportBo.setTotalChanges(totalChangedLines);
            reportBo.setMissedChanges(missedLines);
            if (effectLines != 0)
                reportBo.setCoveredRate(coveredLines * 100 / effectLines);
            else
                //如果该文件无有效改动行，覆盖率设置为100%，仅在报告中展示diff改动；
                reportBo.setCoveredRate(100);
            //“/usr/local/coverage/report/18/tdcore/ChannelInfoEo.java.html”， 保留appName+className，改为相对路径进入html
            String[] parts = incrementalHtmlReport.getAbsolutePath().split("/");
            String link = "./" + parts[parts.length - 2] + "/" + parts[parts.length - 1];
            reportBo.setIncrementalHtml(link);
        } catch (IOException e) {
            log.error("[增量覆盖率]重染色增量覆盖率文件失败：{}", incrementalHtmlReport.getAbsolutePath(), e);
            throw e;// 或者处理其他异常情况
        }
    }

    private Integer sumLines(List<ClassIncrementalBo> report, Function<ClassIncrementalBo, Integer> extractor) {
        return report.stream().filter(ClassIncrementalBo::getStatus).mapToInt(extractor::apply) // 使用方法引用调用对象的方法
                .sum();
    }

    private File initReportFolder(Long requestId, String appName) throws IOException {
        String incrementalPath = String.format(configs.getIncrementalLocalFolder(), requestId).concat(appName);
        File incrementalFolder = new File(incrementalPath);
        if (!incrementalFolder.exists()) {
            if (incrementalFolder.mkdirs()) {
                System.out.println("Folder created successfully.");
            } else {
                log.info("[增量覆盖率]目标结果文件夹（{}）创建失败", requestId);
            }
        } else {
            FileUtils.cleanDirectory(incrementalFolder);
            log.info("[增量覆盖率]目标结果文件夹（{}）存在，清空文件夹重新统计覆盖率", requestId);
        }
        return incrementalFolder;
    }

    /**
     * 将Git路径转化为jacoco以package组织的地址，以便寻找每个类对应的jacoco全量覆盖率结果文件
     *
     * @param path git中class的地址
     * @return 返回jacoco格式的文件路径
     */
    private String convertGitPathToJacocoPath(String path) {
        String marker = "/src/main/java/";
        int startIndex = path.indexOf(marker);
        if (startIndex == -1) {
            return null;
        }
        path = path.substring(startIndex + marker.length());
        int lastIndex = path.lastIndexOf("/");
        String result = path.substring(0, lastIndex).replace("/", ".") + path.substring(lastIndex);
        return result;
    }

    public PageInfo<IncrementalReportResp> list(QueryIncrementalDetailReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<IncrementalReportResp> list = incrementalReportRequestMapper.queryIncrementalReportList(req);
        return new PageInfo<>(list);
    }
}
