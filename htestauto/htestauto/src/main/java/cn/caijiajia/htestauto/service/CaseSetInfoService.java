package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.appdto.BcdsAppPodDetailDTO;
import cn.caijiajia.htestauto.appdto.TaskInfoDTO;
import cn.caijiajia.htestauto.common.ServiceConstant;
import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.resp.EmployeeResp;
import cn.caijiajia.htestauto.common.vo.AddAutoMatedTaskVo;
import cn.caijiajia.htestauto.common.vo.CaseSetInfoVO;
import cn.caijiajia.htestauto.common.vo.TestTaskBasicVo;
import cn.caijiajia.htestauto.comp.BetterCdsComp;
import cn.caijiajia.htestauto.comp.HTestOneComp;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.enums.TaskCaseSourceEnum;
import cn.caijiajia.htestauto.enums.TaskTypeEnum;
import cn.caijiajia.htestauto.exception.ControllerExceptionHandler;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.*;
import cn.caijiajia.htestauto.utils.CronUtils;
import cn.caijiajia.htestauto.utils.DateTimeUtils;
import cn.caijiajia.schedulerplus.css.client.SchedulerClient;
import cn.caijiajia.schedulerplus.css.entity.JobInfo;
import cn.caijiajia.schedulerplus.css.exceptions.JobPersistenceException;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.htestauto.utils.DateTimeUtils.formatTimeStampToDatetime;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@Service
public class CaseSetInfoService {

    @Resource
    private CaseSetInfoMapper caseSetInfoMapper;

    @Resource
    private CaseSetDetailService caseSetDetailService;

    @Resource
    private TaskCaseService taskCaseService;

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private RunService runService;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    @Resource
    private HTestOneComp hTestOneComp;

    @Resource
    private SchedulerClient schedulerClient;

    @Resource
    private CssJobInfoMapper cssJobInfoMapper;

    @Resource
    private CaseSetRunMapper caseSetRunMapper;

    @Resource
    private TaskCaseRunMapper taskCaseRunMapper;

    @Resource
    private DingTalkService dingTalkService;

    @Resource
    private BetterCdsComp betterCdsComp;

    @Resource
    private FlowSubCaseMapper flowSubCaseMapper;

    /**
     * 定时任务执行时间和当前时间可接受的最大差值
     */
    private static final long TIME_DIFF = 10 * 1000L;

    /**
     * 24小时
     */
    private static final Integer DAY_TIME_MILLIS = 24 * 60 * 60 * 1000;

    private static final Logger log = LoggerFactory.getLogger(ControllerExceptionHandler.class);


    public CaseSetInfoVO getById(Long id) {
        CaseSetInfo caseSetInfo = caseSetInfoMapper.findByPrimaryKey(id);
        CaseSetInfoVO result = new CaseSetInfoVO();
        BeanUtils.copyProperties(caseSetInfo, result);
        if (StringUtils.isNotEmpty(caseSetInfo.getApp())) {
            result.setAppList(Arrays.asList(caseSetInfo.getApp().split(",")));
        }
        return result;
    }

    /**
     * 查询执行集列表
     */
    public List<CaseSetInfo> queryList(QueryCaseSetReq req) {
        Condition<CaseSetInfo> condition = new Condition<>(CaseSetInfo.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(CaseSetInfo::getName, "%" + req.getName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getApp())) {
            condition.and().andLike(CaseSetInfo::getApp, "%" + req.getApp() + "%");
        }
        if (StringUtils.isNotEmpty(req.getOwner())) {
            condition.and().andEqual(CaseSetInfo::getOwner, req.getOwner());
        }
        if (CollectionUtils.isNotEmpty(req.getEnvList())) {
            condition.and().andIn(CaseSetInfo::getEnv, req.getEnvList());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(CaseSetInfo::getStatus, req.getStatusList());
        }
        if (CollectionUtils.isNotEmpty(req.getRunModeList())) {
            condition.and().andIn(CaseSetInfo::getRunMode, req.getRunModeList());
        }
        if (CollectionUtils.isNotEmpty(req.getCreateUserList())) {
            condition.and().andIn(CaseSetInfo::getCreatedBy, req.getCreateUserList());
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            condition.and().andEqual(CaseSetInfo::getUpdatedBy, req.getUpdatedBy());
        }
        Hints<CaseSetInfo> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        return caseSetInfoMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 新增执行集
     */
    @Transactional(rollbackOn = Exception.class)
    public Long addCaseSet(AddCaseSetReq req) {
        if (StringUtils.isNotEmpty(req.getCronExpress()) && !CronUtils.isValidExpression(req.getCronExpress())) {
            throw new HTestAutoException("定时任务cron表达式不合法！");
        }
        CaseSetInfo caseSetInfo = new CaseSetInfo();
        BeanUtils.copyProperties(req, caseSetInfo);
        if (CollectionUtils.isNotEmpty(req.getAppList())) {
            caseSetInfo.setApp(String.join(",", req.getAppList()));
        }
        caseSetInfo.setOrg(innerSsoCacheService.getOrgByCommonName(req.getOwner()));
        caseSetInfo.setId(null);
        caseSetInfo.setStatus(null);
        caseSetInfo.setCreatedBy(ParameterThreadLocal.getName());
        caseSetInfo.setUpdatedBy(ParameterThreadLocal.getName());
        if (StringUtils.isNotEmpty(req.getCronExpress())) {
            caseSetInfo.setNextRunTime(CronUtils.getNextRunTime(req.getCronExpress()));
            caseSetInfoMapper.save(caseSetInfo);
            addCaseSetCronJob(caseSetInfo);
        } else {
            caseSetInfoMapper.save(caseSetInfo);
        }
        return caseSetInfo.getId();
    }

    public void addCaseSetCronJob(CaseSetInfo caseSetInfo) {
        //build Cron JobInfo
        JobInfo jobInfo = new JobInfo();
        jobInfo.setJobName(JobEnum.CASE_SET_CRON_JOB.getCode() + "_" + caseSetInfo.getId());
        jobInfo.setJobDescription(caseSetInfo.getName());
        jobInfo.setJobParams(String.valueOf(caseSetInfo.getId()));
        jobInfo.setExtra(String.valueOf(caseSetInfo.getId()));
        jobInfo.setProcessorInfo(JobEnum.CASE_SET_CRON_JOB.getCode());
        jobInfo.setTimeExpression(caseSetInfo.getCronExpress());
        jobInfo.setTimeExpressionType("CRON");
        jobInfo.setAppId(ServiceConstant.SERVICE_NAME);
        // 并发
        jobInfo.setConcurrency(1);
        // 超时阈值
        jobInfo.setInstanceTimeLimit(DAY_TIME_MILLIS);
        try {
            schedulerClient.addJob(jobInfo);
        } catch (JobPersistenceException e) {
            log.error("创建定时任务异常: ", e);
            throw new HTestAutoException("创建定时任务异常");
        }
    }

    public void updateCaseSetCronJobByName(AddCaseSetReq req) {
        Condition<CssJobInfo> condition = new Condition<>(CssJobInfo.class);
        condition.and().andEqual(CssJobInfo::getExtra, String.valueOf(req.getId()));
        JobInfo jobInfo = cssJobInfoMapper.findOne(condition);
        if (Objects.nonNull(jobInfo)) {
            try {
                jobInfo.setJobDescription(req.getName());
                schedulerClient.updateJob(jobInfo);
            } catch (JobPersistenceException e) {
                log.error("更新定时任务异常：", e);
                throw new HTestAutoException("更新定时任务异常");
            }
        }
    }

    public JobInfo findCronJobById(AddCaseSetReq req) {
        Condition<CssJobInfo> condition = new Condition<>(CssJobInfo.class);
        condition.and().andEqual(CssJobInfo::getExtra, String.valueOf(req.getId()));
        return cssJobInfoMapper.findOne(condition);
    }

    /**
     * 编辑执行集
     */
    @Transactional(rollbackOn = Exception.class)
    public void updateCaseSet(AddCaseSetReq req) {
        CaseSetInfo caseSetInfo = new CaseSetInfo();
        BeanUtils.copyProperties(req, caseSetInfo);
        caseSetInfo.setUpdatedBy(ParameterThreadLocal.getName());
        CaseSetInfo oldCaseSetInfo = caseSetInfoMapper.findByPrimaryKey(req.getId());
        if (!oldCaseSetInfo.getOwner().equals(req.getOwner())) {
            caseSetInfo.setOrg(innerSsoCacheService.getOrgByCommonName(req.getOwner()));
        }
        if (!oldCaseSetInfo.getName().equals(req.getName())) {
            updateCaseSetCronJobByName(req);
        }
        caseSetInfoMapper.updateByPrimaryKey(caseSetInfo);

        JobInfo jobInfo = findCronJobById(req);
        if (req.getCronExpress() != null) {
            if (StringUtils.isNotEmpty(req.getCronExpress()) && Objects.nonNull(jobInfo)) {
                jobInfo.setTimeExpression(req.getCronExpress());
                try {
                    schedulerClient.updateJob(jobInfo);
                } catch (JobPersistenceException e) {
                    log.error("更新定时任务异常：", e);
                    throw new HTestAutoException("更新定时任务异常");
                }
            } else if (StringUtils.isNotEmpty(req.getCronExpress()) && Objects.isNull(jobInfo) && StatusEnum.VALID.getCode().equals(oldCaseSetInfo.getStatus())) {
                oldCaseSetInfo.setCronExpress(req.getCronExpress());
                addCaseSetCronJob(oldCaseSetInfo);
            } else if (StringUtils.isEmpty(req.getCronExpress()) && Objects.nonNull(jobInfo)) {
                Condition<CssJobInfo> condition = new Condition<>(CssJobInfo.class);
                condition.and().andEqual(CssJobInfo::getExtra, String.valueOf(req.getId()));
                cssJobInfoMapper.delete(condition);
            }
        } else if (req.getStatus() != null) {
            if (StatusEnum.INVALID.getCode().equals(req.getStatus()) && Objects.nonNull(jobInfo)) {
                Condition<CssJobInfo> condition = new Condition<>(CssJobInfo.class);
                condition.and().andEqual(CssJobInfo::getExtra, String.valueOf(req.getId()));
                cssJobInfoMapper.delete(condition);
            } else if (StatusEnum.VALID.getCode().equals(req.getStatus()) && StringUtils.isNotEmpty(oldCaseSetInfo.getCronExpress()) && Objects.isNull(jobInfo)) {
                addCaseSetCronJob(oldCaseSetInfo);
            }
        }
    }

    /**
     * 删除用例集，逻辑删除
     */
    public void deleteCaseSet(Long id) {
        CaseSetInfo caseSetInfo = new CaseSetInfo();
        caseSetInfo.setId(id);
        caseSetInfo.setStatus(StatusEnum.INVALID.getCode());
        caseSetInfo.setUpdatedBy(ParameterThreadLocal.getName());
        caseSetInfoMapper.updateByPrimaryKey(caseSetInfo);
    }

    /**
     * 定时开始后，刷新下次执行时间
     *
     * @param id 主键ID
     */
    public void calNextRunTime(Long id) {
        CaseSetInfo caseSetInfo = caseSetInfoMapper.findByPrimaryKey(id);
        if (StringUtils.isNotEmpty(caseSetInfo.getCronExpress())) {
            return;
        }
        Long nextRunTime = CronUtils.getNextRunTime(caseSetInfo.getCronExpress());
        CaseSetInfo newCaseSet = new CaseSetInfo();
        newCaseSet.setId(id);
        newCaseSet.setNextRunTime(nextRunTime);
        caseSetInfoMapper.updateByPrimaryKey(newCaseSet);
    }

    /**
     * 获取所有定时地执行集
     */
    private List<CaseSetInfo> getAllValidCronTask() {
        Condition<CaseSetInfo> condition = new Condition<>(CaseSetInfo.class);
        condition.and().andIsNotNull(CaseSetInfo::getCronExpress);
        condition.and().andIsNotNull(CaseSetInfo::getNextRunTime);
        condition.and().andEqual(CaseSetInfo::getStatus, StatusEnum.VALID.getCode());
        return caseSetInfoMapper.findAllByCondition(condition);
    }

    /**
     * 获取所有CICD的执行集
     *
     * @param env 环境
     * @param app 应用名
     */
    private List<CaseSetInfo> getAllValidCICDTask(String env, String app) {
        List<CaseSetInfo> result = new ArrayList<>();
        Condition<CaseSetInfo> condition = new Condition<>(CaseSetInfo.class);
        condition.and().andEqual(CaseSetInfo::getStatus, StatusEnum.VALID.getCode());
        condition.and().andEqual(CaseSetInfo::getEnv, env);
        condition.and().andIsNotNull(CaseSetInfo::getApp);
        List<CaseSetInfo> caseSetInfoList = caseSetInfoMapper.findAllByCondition(condition);
        for (CaseSetInfo caseSetInfo : caseSetInfoList) {
            List<CaseSetDetail> caseSetDetails = caseSetDetailService.getByCaseSetId(caseSetInfo.getId());
            Set<String> appSet = new HashSet<>(Arrays.asList(caseSetInfo.getApp().split(",")));
            if (appSet.contains(app) && !CollectionUtils.isEmpty(caseSetDetails)) {
                result.add(caseSetInfo);
            }
        }
        return result;
    }

    /**
     * 找到下次运行时间和当前时间在误差之内的所有定时执行集
     */
    public List<CaseSetInfo> getNeedRunCronTask() {
        List<CaseSetInfo> allCaseSet = this.getAllValidCronTask();
        long currentTime = System.currentTimeMillis();
        return allCaseSet.stream()
                .filter(caseSetInfo -> Math.abs(currentTime - caseSetInfo.getNextRunTime()) <= TIME_DIFF)
                .collect(Collectors.toList());
    }

    public AddAutoMatedTaskVo buildTask(CaseSetInfo caseSetInfo, String taskType) {
        AddAutoMatedTaskVo autoMatedTaskVo = new AddAutoMatedTaskVo();
        Long currentTime = System.currentTimeMillis();
        autoMatedTaskVo.setTags(String.valueOf(caseSetInfo.getId()));
        autoMatedTaskVo.setName(caseSetInfo.getName() + '_' + TaskTypeEnum.getDescriptionByName(taskType) + '_' + formatTimeStampToDatetime(currentTime));
        autoMatedTaskVo.setStatus(TaskStatusEnum.Prepare.getCode());
        autoMatedTaskVo.setType(taskType);
        autoMatedTaskVo.setPlannedStartTime(currentTime);
        autoMatedTaskVo.setPlannedEndTime(currentTime + DAY_TIME_MILLIS);
        autoMatedTaskVo.setPlannedManhour(8.0f);
        autoMatedTaskVo.setActor(caseSetInfo.getOwner());
        return autoMatedTaskVo;
    }

    /**
     * 执行用例集
     */
    public TestTaskBasicVo runCaseSet(CaseSetInfo caseSetInfo, String taskType) {
        List<CaseSetDetail> caseSetDetails = caseSetDetailService.getByCaseSetId(caseSetInfo.getId());
        if (CollectionUtils.isEmpty(caseSetDetails)) {
            return null;
        }
        // 用例集中，已启用的用例
        List<Long> caseIds = caseSetDetails.stream().filter(caseSetDetail -> caseSetDetail.getEnable() == 1).map(CaseSetDetail::getCaseId).collect(Collectors.toList());
        List<CaseInfoDO> caseInfoDOList = caseInfoService.getByIds(caseIds);
        if (CollectionUtils.isEmpty(caseInfoDOList)) {
            return null;
        }
        //1.调用htestone创建回归任务
        AddAutoMatedTaskVo autoMatedTaskVo = buildTask(caseSetInfo, taskType);
        Long taskId = hTestOneComp.addTask(autoMatedTaskVo);
        //2.任务和用例绑定
        caseIds.forEach(caseId -> taskCaseService.addTaskCase(taskId, caseId, TaskCaseSourceEnum.REUSE.getCode(), caseSetInfo.getCreatedBy()));
        //3.组装触发参数
        RunCaseReq runCaseReq = new RunCaseReq();
        runCaseReq.setTaskId(taskId);
        runCaseReq.setRunIds(Collections.emptyList());
        runCaseReq.setAll(Boolean.TRUE);
        runCaseReq.setRunMode(caseSetInfo.getRunMode());
        runCaseReq.setFlowCaseMode(FlowCaseRunModeEnum.RE_RUN.getCode());
        runService.runTaskCaseFromCaseSet(runCaseReq, caseInfoDOList, caseSetInfo.getEnv(), caseSetInfo.getOwner());
        // 4. 返回任务信息
        TestTaskBasicVo taskBasicVo = new TestTaskBasicVo();
        taskBasicVo.setTaskId(taskId);
        taskBasicVo.setTaskName(autoMatedTaskVo.getName());
        return taskBasicVo;
    }

    /**
     * 执行CICD执行集，从bcds流水线中触发
     *
     * @param req 请求参数
     */
    @Transactional(rollbackOn = Exception.class)
    public void runCICDTask(RunFromCICDReq req) {
        if (StringUtils.isEmpty(req.getRunId()) || StringUtils.isEmpty(req.getAppName()) || StringUtils.isEmpty(req.getAppVersion())) {
            log.error("BCDS流水线触发自动化用例缺少参数~");
            throw new HTestAutoException("BCDS流水线触发自动化用例缺少参数~");
        }
        List<CaseSetInfo> needRunTasks = this.getAllValidCICDTask(req.getEnv(), req.getAppName());
        if (CollectionUtils.isEmpty(needRunTasks)) {
            log.info("未配置执行集或执行集未启用，应用为：{}", req.getAppName());
            throw new HTestAutoException("未配置执行集或执行集未启用，应用为：" + req.getAppName());
        }
        for (CaseSetInfo needRunTask : needRunTasks) {
            runCaseSetTask(TaskTypeEnum.REGRESSION_CICD.getName(), req, needRunTask);
        }
    }

    public void runCaseSetTask(String taskTypeCode, RunFromCICDReq req, CaseSetInfo needRunTask) {
        TestTaskBasicVo testTaskBasicVo = this.runCaseSet(needRunTask, taskTypeCode);
        if (Objects.isNull(testTaskBasicVo)) {
            log.info("执行集下未配置用例或用例未启用，应用为：{}", req.getAppName());
            throw new HTestAutoException("执行集下未配置用例或用例未启用");
        } else {
            CaseSetRun caseSetRun = new CaseSetRun();
            caseSetRun.setCaseSetId(needRunTask.getId());
            caseSetRun.setType(taskTypeCode);
            caseSetRun.setTaskId(testTaskBasicVo.getTaskId());
            caseSetRun.setTaskName(testTaskBasicVo.getTaskName());
            caseSetRun.setRunId(req.getRunId());
            caseSetRun.setAppName(req.getAppName());
            caseSetRun.setAppVersion(req.getAppVersion());
            caseSetRunMapper.save(caseSetRun);
        }
    }

    /**
     * 执行集-手动触发
     *
     * @param caseSetId 执行集ID
     */
    public void runManualTask(Long caseSetId) {
        CaseSetInfo caseSetInfo = caseSetInfoMapper.findByPrimaryKey(caseSetId);
        RunFromCICDReq req = new RunFromCICDReq();
        this.runCaseSetTask(TaskTypeEnum.REGRESSION_MANUAL.getName(), req, caseSetInfo);
    }

    public String getRunResult(String runId) {
        log.info("轮训获取执行集结果, runId: {}", runId);
        List<CaseSetRun> caseSetRunList = findCaseSetRun(runId, null, null);
        if (CollectionUtils.isEmpty(caseSetRunList)) {
            log.info("未找到执行集运行记录, runId: {}", runId);
            return CaseSetRunStatusEnum.UNPLACED.getDescription();
        }
        Set<Integer> statusList = caseSetRunList.stream().map(CaseSetRun::getStatus).collect(Collectors.toSet());
        log.info("执行集运行状态列表: {}", statusList);
        if (statusList.contains(CaseSetRunStatusEnum.RUNNING.getCode()) || statusList.contains(CaseSetRunStatusEnum.PREPARE.getCode())) {
            return CaseSetRunStatusEnum.RUNNING.getDescription();
        } else if (statusList.contains(CaseSetRunStatusEnum.FAIL.getCode())) {
            return CaseSetRunStatusEnum.FAIL.getDescription();
        } else {
            return CaseSetRunStatusEnum.SUCCESS.getDescription();
        }
    }

    public List<CaseSetRun> findCaseSetRun(String runId, Integer status, Long taskId) {
        Condition<CaseSetRun> condition = new Condition<>(CaseSetRun.class);
        if (StringUtils.isNotEmpty(runId)) {
            condition.and().andEqual(CaseSetRun::getRunId, runId);
        }
        if (status != null) {
            condition.and().andEqual(CaseSetRun::getStatus, status);
        }
        if (taskId != null) {
            condition.and().andEqual(CaseSetRun::getTaskId, taskId);
        }
        return caseSetRunMapper.findAllByCondition(condition);
    }

    @Transactional(rollbackOn = Exception.class)
    public void batchProcessCaseSetRunResults(JobInfo jobInfo) {
        Condition<CaseSetRun> condition = new Condition<>(CaseSetRun.class);
        condition.and().andEqual(CaseSetRun::getStatus, CaseSetRunStatusEnum.PREPARE.getCode());
        List<CaseSetRun> prepareCaseSetRunList = caseSetRunMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(prepareCaseSetRunList)) {
            log.info("未找到状态为待执行的执行集执行记录");
            return;
        }
        log.info("准备处理待执行的执行集执行记录: {}", prepareCaseSetRunList);
        // 2.2、获取任务执行结果
        for (CaseSetRun prepareCaseSetRun : prepareCaseSetRunList) {
            List<TaskCaseRunDO> caseRunList = taskCaseRunMapper.getByTaskId(prepareCaseSetRun.getTaskId());
            log.info("任务中用例列表: {}", caseRunList);
            if (CollectionUtils.isNotEmpty(caseRunList)) {
                // 2.3、 判断任务是否全部执行结束
                boolean allDone = caseRunList.stream().allMatch(taskCaseRunDO -> RunStatusEnum.getRunDoneStatusList().contains(taskCaseRunDO.getRunStatus()));
                log.info("任务是否全部执行结束: {}, taskId={}", allDone, prepareCaseSetRun.getTaskId());
                if (!allDone) {
                    log.info("任务未全部执行结束, taskId: {}", prepareCaseSetRun.getTaskId());
                } else {
                    // 2.4、任务中用例全部执行结束
                    int total = caseRunList.size();
                    int success = Math.toIntExact(caseRunList.stream().filter(taskCaseRunDO -> RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())).count());
                    int fail = Math.toIntExact(caseRunList.stream().filter(taskCaseRunDO -> RunStatusEnum.FAILED.getCode().equals(taskCaseRunDO.getRunStatus())).count());
                    Date minData = DateTimeUtils.formatTimeStampToDatetimeDate(caseRunList.stream().map(TaskCaseRunDO::getRunStart).min(Comparator.naturalOrder()).orElse(null));
                    log.info("任务开始时间: {}", minData);
                    Date maxData = DateTimeUtils.formatTimeStampToDatetimeDate(caseRunList.stream().map(TaskCaseRunDO::getRunEnd).max(Comparator.naturalOrder()).orElse(null));
                    log.info("任务结束时间: {}", maxData);
                    Long duration = DateTimeUtils.getTimeInterval(minData, maxData);
                    log.info("任务执行时长: {}", duration);
                    prepareCaseSetRun.setTotal(total);
                    prepareCaseSetRun.setSuccess(success);
                    prepareCaseSetRun.setFail(fail);
                    prepareCaseSetRun.setStartAt(minData);
                    prepareCaseSetRun.setEndAt(maxData);
                    prepareCaseSetRun.setDuration(duration);
                    prepareCaseSetRun.setStatus(fail > 0 ? CaseSetRunStatusEnum.FAIL.getCode() : CaseSetRunStatusEnum.SUCCESS.getCode());
                    prepareCaseSetRun.setUpdatedAt(null);
                    log.info("已完成的任务, 设置对应数据值：{}", prepareCaseSetRun);
                    /*if (!TaskTypeEnum.REGRESSION_CICD.getName().equals(prepareCaseSetRun.getType())) {
                        // 定时任务，查询当前应用最新Sit部署版本
                        String appList = getCronJobAppList(prepareCaseSetRun.getCaseSetId(), caseRunList);
                        log.info("非CICD任务, 设置应用列表：{}", appList);
                        prepareCaseSetRun.setAppList(appList);
                    }*/
                    // 定时任务，查询当前应用最新Sit部署版本
                    String appList = getCronJobAppList(prepareCaseSetRun.getCaseSetId(), caseRunList);
                    log.info("所有任务, 设置应用列表：{}", appList);
                    prepareCaseSetRun.setAppList(appList);

                    caseSetRunMapper.updateByPrimaryKey(prepareCaseSetRun);
                    // 6.2、判断是否要钉钉提醒
                    caseSetRunSendMessage(prepareCaseSetRun);
                }
            } else {
                log.info("未找到任务执行记录, taskId: {}", prepareCaseSetRun.getTaskId());
            }
        }
    }

    private String getCronJobAppList(Long caseSetId, List<TaskCaseRunDO> caseRunDoneList) {
        CaseSetInfo caseSetInfo = caseSetInfoMapper.findByPrimaryKey(caseSetId);
        List<BcdsAppPodDetailDTO> appPodDetailDTOList = new ArrayList<>(4);

        if (StringUtils.isNotEmpty(caseSetInfo.getApp())) {
            // 如果配置了应用，就去找当前BCDS sit应用信息
            List<String> appList = Arrays.asList(caseSetInfo.getApp().split(","));
            return getAppListToStringList(appPodDetailDTOList, appList);
        } else {
            // 找定时任务里面用例的所属应用
            List<Long> singleAndSubCases = new ArrayList<>(10);
            List<Long> singleCaseIds = caseRunDoneList.stream().filter(taskCaseRunDO -> CaseTypeEnum.SINGLE.getCode().equals(taskCaseRunDO.getCaseType())).map(TaskCaseRunDO::getCaseId).collect(Collectors.toList());
            List<Long> flowCaseIds = caseRunDoneList.stream().filter(taskCaseRunDO -> CaseTypeEnum.FLOW.getCode().equals(taskCaseRunDO.getCaseType())).map(TaskCaseRunDO::getCaseId).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(flowCaseIds)) {
                Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
                condition.and().andIn(FlowSubCase::getCaseId, flowCaseIds);
                List<FlowSubCase> flowSubCaseList = flowSubCaseMapper.findAllByCondition(condition);
                if (CollectionUtils.isNotEmpty(flowSubCaseList)) {
                    singleAndSubCases.addAll(flowSubCaseList.stream().map(FlowSubCase::getSubCaseId).collect(Collectors.toList()));
                }
            }
            if (CollectionUtils.isNotEmpty(singleCaseIds)) {
                singleAndSubCases.addAll(singleCaseIds);
            }
            List<CaseInfoDO> caseInfos = caseInfoService.getByIds(singleAndSubCases);
            List<String> appList = caseInfos.stream().map(CaseInfoDO::getEntityApp).distinct().collect(Collectors.toList());
            return getAppListToStringList(appPodDetailDTOList, appList);
        }
    }

    private String getAppListToStringList(List<BcdsAppPodDetailDTO> appPodDetailDTOList, List<String> appList) {
        for (String app : appList) {
            List<BcdsAppPodDetailDTO> podList = betterCdsComp.getAppRunningPodList(app);
            log.info("获取bcds当前环境制品详情,appName={}, appPodDetailDTOList: {}", app, appPodDetailDTOList);
            if (CollectionUtils.isNotEmpty(podList)) {
                appPodDetailDTOList.add(podList.get(0));
            }
        }
        return appPodDetailDTOList.stream().map(bcdsAppPodDetailDTO -> bcdsAppPodDetailDTO.getAppName() + ":" + bcdsAppPodDetailDTO.getVersion()).collect(Collectors.joining(","));
    }

    /**
     * 最后一个执行集执行完成后，钉钉提醒
     *
     * @param caseSetRunUpdate 执行集执行记录
     */
    private void caseSetRunSendMessage(CaseSetRun caseSetRunUpdate) {
        List<CaseSetRun> caseSetRunList = new ArrayList<>(10);
        if (TaskTypeEnum.REGRESSION_MANUAL.getName().equals(caseSetRunUpdate.getType())) {
            log.info("手动触发任务不需要钉钉提醒， 执行集ID： {}", caseSetRunUpdate.getCaseSetId());
            return;
        } else if (TaskTypeEnum.REGRESSION_CICD.getName().equals(caseSetRunUpdate.getType())) {
            caseSetRunList = findCaseSetRun(caseSetRunUpdate.getRunId(), null, null);
        } else if (TaskTypeEnum.REGRESSION_TIMED.getName().equals(caseSetRunUpdate.getType())) {
            caseSetRunList.add(caseSetRunUpdate);
        }

        if (CollectionUtils.isNotEmpty(caseSetRunList)) {
            Set<Integer> statusList = caseSetRunList.stream().map(CaseSetRun::getStatus).collect(Collectors.toSet());

            if (statusList.contains(CaseSetRunStatusEnum.PREPARE.getCode()) || statusList.contains(CaseSetRunStatusEnum.RUNNING.getCode())) {
                log.info("不需要钉钉提醒，执行集运行状态列表: {}, runId: {}", statusList, caseSetRunUpdate.getRunId());
            } else {
                // 1、找出执行结果失败的，执行集ID
                caseSetRunList.forEach(caseSetRun -> {
                    if (CaseSetRunStatusEnum.FAIL.getCode().equals(caseSetRun.getStatus())) {
                        CaseSetInfo caseSetInfo = caseSetInfoMapper.findByPrimaryKey(caseSetRun.getCaseSetId());
                        EmployeeResp employeeResp = innerSsoCacheService.getByCommonName(caseSetInfo.getOwner());
                        sendCaseSetRunResultDingMessage(caseSetRun, employeeResp);
                    } else if (CaseSetRunStatusEnum.SUCCESS.getCode().equals(caseSetRun.getStatus())) {
                        // 1、调用测试管理平台接口，任务状态翻转为已维护
                        log.info("调用测试管理平台接口，任务状态翻转为已维护，任务ID: {}", caseSetRun.getTaskId());
                        turnOffTestTaskStatus(caseSetRun.getTaskId());
                    }
                });
            }
        }
    }

    /**
     * 发送钉钉通知
     *
     * @param caseSetRun 执行记录信息，employeeResp 用户信息
     */
    private void sendCaseSetRunResultDingMessage(CaseSetRun caseSetRun, EmployeeResp employeeResp) {
        Map<String, Object> params = new HashMap<>();
        params.put("noticeName", "自动化测试回归任务通知");
        params.put("taskId", caseSetRun.getTaskId());
        params.put("taskName", caseSetRun.getTaskName());
        params.put("taskType", TaskTypeEnum.getDescriptionByName(caseSetRun.getType()));
        params.put("taskOwner", employeeResp.getName());
        params.put("total", caseSetRun.getTotal());
        params.put("success", caseSetRun.getSuccess());
        params.put("fail", caseSetRun.getFail());
        params.put("startAt", DateTimeUtils.formatDateToDateString(caseSetRun.getStartAt()));
        params.put("duration", caseSetRun.getDuration());
        if (TaskTypeEnum.REGRESSION_TIMED.getName().equals(caseSetRun.getType())) {
            Map<String, Object> sengGroupMarkdownMessage = new HashMap<>(params);
            dingTalkService.sendMessageByRobot(DingTalkMsgTemplateEnum.AUTOMATED_TIMED_MESSAGE_ENUM.getKey(),
                    employeeResp.getUserId(), sengGroupMarkdownMessage);
        } else if (TaskTypeEnum.REGRESSION_CICD.getName().equals(caseSetRun.getType())) {
            params.put("runId", caseSetRun.getRunId());
            params.put("appName", caseSetRun.getAppName());
            params.put("appVersion", caseSetRun.getAppVersion());
            Map<String, Object> sengGroupMarkdownMessage = new HashMap<>(params);
            dingTalkService.sendMessageByRobot(DingTalkMsgTemplateEnum.AUTOMATED_CICD_MESSAGE_ENUM.getKey(),
                    employeeResp.getUserId(), sengGroupMarkdownMessage);
        }
    }

    /**
     * 查询执行集执行记录
     *
     * @param req 入参
     * @return 执行集执行记录列表
     */
    public List<CaseSetRun> queryCaseSetRunList(QueryCaseSetRunReq req) {
        Condition<CaseSetRun> condition = new Condition<>(CaseSetRun.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(CaseSetRun::getTaskName, "%" + req.getName() + "%");
        }
        if (req.getCaseSetId() != null) {
            condition.and().andEqual(CaseSetRun::getCaseSetId, req.getCaseSetId());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(CaseSetRun::getStatus, req.getStatusList());
        }
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(CaseSetRun::getType, req.getTypeList());
        }
        if (StringUtils.isNotEmpty(req.getAppName()) && StringUtils.isEmpty(req.getVersion())) {
            condition.and().andEqual(CaseSetRun::getAppName, req.getAppName()).orLike(CaseSetRun::getAppList, "%" + req.getAppName() + "%");
        }
        if (StringUtils.isEmpty(req.getAppName()) && StringUtils.isNotEmpty(req.getVersion())) {
            condition.and().andEqual(CaseSetRun::getAppVersion, req.getVersion()).orLike(CaseSetRun::getAppList, "%" + req.getVersion() + "%");
        }
        if (StringUtils.isNotEmpty(req.getAppName()) && StringUtils.isNotEmpty(req.getVersion())) {
            condition.and().andEqual(CaseSetRun::getAppName, req.getAppName()).andEqual(CaseSetRun::getAppVersion, req.getVersion());
            condition.or().andLike(CaseSetRun::getAppList, "%" + req.getAppName() + ":" + req.getVersion() + "%");
        }
        Hints<CaseSetRun> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        return caseSetRunMapper.findAllByConditionHints(condition, hints);
    }


    public List<CaseSetRun> queryCaseSetRunListByApp(QueryCaseSetRunReq req) {
        Condition<CaseSetRun> condition = new Condition<>(CaseSetRun.class);
        if (StringUtils.isNotEmpty(req.getAppName())) {
            condition.and().andEqual(CaseSetRun::getAppName, req.getAppName());
        }

        if (StringUtils.isNotEmpty(req.getVersion())) {
            condition.and().andEqual(CaseSetRun::getAppVersion, req.getVersion());
        }
        condition.and().andIn(CaseSetRun::getStatus,
                ImmutableList.of(CaseSetRunStatusEnum.SUCCESS.getCode(), CaseSetRunStatusEnum.FAIL.getCode()));

        Hints<CaseSetRun> hints = new Hints<>();
        hints.addSort("start_at", Direction.DESC);
        //return caseSetRunMapper.findAllByConditionHints(condition, hints);
        List<CaseSetRun> caseSetRuns = caseSetRunMapper.findAllByConditionHints(condition, hints);

        caseSetRuns.stream().forEach(caseSetRun -> {
            // 获取执行集任务执行结果
            List<TaskCaseRunDO> caseRunList = taskCaseRunMapper.getByTaskIds(ImmutableList.of(caseSetRun.getTaskId()));
            if (CollectionUtils.isNotEmpty(caseRunList)) {
                int total = caseRunList.size();
                int success = Math.toIntExact(caseRunList.stream().filter(taskCaseRunDO -> RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())).count());
                int fail = Math.toIntExact(caseRunList.stream().filter(taskCaseRunDO -> RunStatusEnum.FAILED.getCode().equals(taskCaseRunDO.getRunStatus())).count());
                Date minData = DateTimeUtils.formatTimeStampToDatetimeDate(caseRunList.stream().map(TaskCaseRunDO::getRunStart).min(Comparator.naturalOrder()).orElse(null));
                Date maxData = DateTimeUtils.formatTimeStampToDatetimeDate(caseRunList.stream().map(TaskCaseRunDO::getRunEnd).max(Comparator.naturalOrder()).orElse(null));
                Long duration = DateTimeUtils.getTimeInterval(minData, maxData);

                caseSetRun.setTotal(total);
                caseSetRun.setSuccess(success);
                caseSetRun.setFail(fail);
                caseSetRun.setDuration(duration);
                caseSetRun.setStartAt(minData);
                caseSetRun.setEndAt(maxData);
                caseSetRun.setStatus(fail > 0 ? CaseSetRunStatusEnum.FAIL.getCode() : CaseSetRunStatusEnum.SUCCESS.getCode());
            }
        });

        List<CaseSetRun> caseSetRuns_02 = queryCaseSetRunListByAppList(req);

        if (CollectionUtils.isEmpty(caseSetRuns_02)) {
            return caseSetRuns;
        }
        if (CollectionUtils.isEmpty(caseSetRuns)) {
            return caseSetRuns_02;
        }
        caseSetRuns.addAll(caseSetRuns_02);
        return caseSetRuns;
    }

    public List<CaseSetRun> queryCaseSetRunListByAppList(QueryCaseSetRunReq req) {
        Condition<CaseSetRun> condition = new Condition<>(CaseSetRun.class);
        if (StringUtils.isEmpty(req.getAppName()) || StringUtils.isEmpty(req.getVersion())) {
            return Collections.emptyList();
        }
        condition.and().andLike(CaseSetRun::getAppList, "%" + req.getAppName() + ":" + req.getVersion() + "%");
        condition.and().andIn(CaseSetRun::getStatus,
                ImmutableList.of(CaseSetRunStatusEnum.SUCCESS.getCode(), CaseSetRunStatusEnum.FAIL.getCode()));
        Hints<CaseSetRun> hints = new Hints<>();
        hints.addSort("start_at", Direction.DESC);
        List<CaseSetRun> caseSetRuns = caseSetRunMapper.findAllByConditionHints(condition, hints);

        caseSetRuns.stream().forEach(caseSetRun -> {
            // 获取执行集任务执行结果
            List<TaskCaseRunDO> caseRunList = taskCaseRunMapper.getByTaskIds(ImmutableList.of(caseSetRun.getTaskId()));
            if (CollectionUtils.isNotEmpty(caseRunList)) {
                int total = caseRunList.size();
                int success = Math.toIntExact(caseRunList.stream().filter(taskCaseRunDO -> RunStatusEnum.SUCCESS.getCode().equals(taskCaseRunDO.getRunStatus())).count());
                int fail = Math.toIntExact(caseRunList.stream().filter(taskCaseRunDO -> RunStatusEnum.FAILED.getCode().equals(taskCaseRunDO.getRunStatus())).count());
                Date minData = DateTimeUtils.formatTimeStampToDatetimeDate(caseRunList.stream().map(TaskCaseRunDO::getRunStart).min(Comparator.naturalOrder()).orElse(null));
                Date maxData = DateTimeUtils.formatTimeStampToDatetimeDate(caseRunList.stream().map(TaskCaseRunDO::getRunEnd).max(Comparator.naturalOrder()).orElse(null));
                Long duration = DateTimeUtils.getTimeInterval(minData, maxData);

                caseSetRun.setTotal(total);
                caseSetRun.setSuccess(success);
                caseSetRun.setFail(fail);
                caseSetRun.setDuration(duration);
                caseSetRun.setStartAt(minData);
                caseSetRun.setEndAt(maxData);
                caseSetRun.setStatus(fail > 0 ? CaseSetRunStatusEnum.FAIL.getCode() : CaseSetRunStatusEnum.SUCCESS.getCode());
            }
        });

        return caseSetRuns;
    }

    /**
     * 翻转CICD，定时任务状态
     *
     * @param taskId,type 任务状态，任务类型
     */
    public void turnOffCaseSetRun(Long taskId, String type) {
        // 1、通过API触发的状态翻转，需要校验任务下用例的状态
        if (StringUtils.isNotEmpty(type)) {
            TaskInfoDTO taskInfoDTO = hTestOneComp.getTaskInfo(taskId);
            List<TaskCaseDO> taskCaseDOList = taskCaseService.getByTaskId(taskId);
            if (CollectionUtils.isNotEmpty(taskCaseDOList)) {
                List<Long> caseIds = taskCaseDOList.stream().map(TaskCaseDO::getCaseId).collect(Collectors.toList());
                BatchEditCaseInfoReq batchEditCaseInfoReq = new BatchEditCaseInfoReq();
                batchEditCaseInfoReq.setIds(caseIds);
                batchEditCaseInfoReq.setStatus(CaseStatusEnum.DONE.getCode());
                batchEditCaseInfoReq.setTaskId(taskId);
                batchEditCaseInfoReq.setUpdateSwitch(CommonSwitchEnum.NO.getCode());
                caseInfoService.batchUpdateCaseInfo(batchEditCaseInfoReq);
                // 1.1 调用HTestOne接口翻转状态
                //turnOffTestTaskStatus(taskId);
                if (TaskTypeEnum.getTaskFilterSet().contains(taskInfoDTO.getType())) {
                    OtherTaskTurnOffReq turnOffReq = new OtherTaskTurnOffReq();
                    turnOffReq.setActualStartTime(taskInfoDTO.getCreateTime());
                    turnOffReq.setActualEndTime(System.currentTimeMillis());
                    Float duration = (float) ((System.currentTimeMillis() - taskInfoDTO.getCreateTime()) / 3600 / 1000);
                    turnOffReq.setActualManhour(duration);
                    turnOffReq.setNumber(taskId);
                    //todo 设置tag为42a847b5_V2.1_changeApiDelete
                    hTestOneComp.turnOffTask(turnOffReq);
                } else {
                    turnOffTestTaskStatus(taskId);
                }
            }else{
                //当任务下没有用例时，给出提示
                throw new HTestAutoException("当前任务下没有可维护的用例！");

            }
        } else {
            // 2、直接调用HTestOne的接口，翻转状态
            turnOffTestTaskStatus(taskId);
        }
    }

    /**
     * 调用HTestOne接口翻转状态
     *
     * @param taskId 任务ID
     */
    public void turnOffTestTaskStatus(Long taskId) {
        // 2、直接调用HTestOne的接口，翻转状态
        List<CaseSetRun> caseSetRunList = findCaseSetRun(null, null, taskId);
        if (CollectionUtils.isNotEmpty(caseSetRunList)) {
            CaseSetRun caseSetRun = caseSetRunList.get(0);
            OtherTaskTurnOffReq req = new OtherTaskTurnOffReq();
            req.setActualStartTime(caseSetRun.getStartAt().getTime());
            req.setActualEndTime(caseSetRun.getEndAt().getTime());
            Float duration = (float) (caseSetRun.getDuration() / 3600);
            req.setActualManhour(duration);
            req.setNumber(taskId);
            hTestOneComp.turnOffTask(req);
        }
    }

    public List<CaseSetInfo> getListAll() {
        return caseSetInfoMapper.findAll();
    }

    public void updateCaseSetRun(CaseSetRun caseSetRun) {
        caseSetRunMapper.updateByPrimaryKey(caseSetRun);
    }
}
