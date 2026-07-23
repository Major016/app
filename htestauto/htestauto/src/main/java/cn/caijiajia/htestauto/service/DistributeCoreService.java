package cn.caijiajia.htestauto.service;

import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.TaskCaseRunDO;
import cn.caijiajia.htestauto.domain.TaskCaseRunLog;
import cn.caijiajia.htestauto.domain.TestAgent;
import cn.caijiajia.htestauto.dto.contant.RedisKeyConstant;
import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.mapper.TaskCaseRunLogMapper;
import cn.caijiajia.htestauto.utils.HTestAutoUtils;
import cn.caijiajia.htestauto.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/8
 */
@Service
@Slf4j
public class DistributeCoreService {

    @Resource
    private RedisUtils redisUtils;

    @Autowired
    private Configs configs;

    @Resource
    private TaskCaseRunLogMapper taskCaseRunLogMapper;

    @Resource
    private TaskCaseRunService taskCaseRunService;

    @Resource
    private TestAgentService testAgentService;

    /** 调用engine执行用例，接口路径 */
    private static final String ENGINE_API_PATH = "/htestengine/entry/run/case";


    /** 分发用例。在这之前，执行用例时，设置用例状态=排队中
     * @param triggerRunDTOList 执行用例基本信息
     * */
    @Async("runCase")
    public void distributeCase(List<TriggerRunDTO> triggerRunDTOList) {
        if (CollectionUtils.isEmpty(triggerRunDTOList)) {
            return;
        }
        //【必需符合】只有流程用例类型为web，子用例才能存在web用例
//        Map<Integer, List<TriggerRunDTO>> runDoMap = triggerRunDTOList.stream()
//                .collect(Collectors.groupingBy(TriggerRunDTO::getEntityType));
//        if(runDoMap.isEmpty()){
//            return;
//        }
//        log.info("用例runDoMap:{}", runDoMap);
//        List<TriggerRunDTO> webRunDTOS = runDoMap.get(TestEntityTypeEnum.WEB.getCode());
//        List<TriggerRunDTO> apiRunDTOS = runDoMap.get(TestEntityTypeEnum.API.getCode());

        //web、job、data类型 和 api类型
        List<TriggerRunDTO> apiRunDTOS = triggerRunDTOList.stream()
                .filter(t -> TestEntityTypeEnum.API.getCode().equals(t.getEntityType()))
                .collect(Collectors.toList());

        List<TriggerRunDTO> webRunDTOS = triggerRunDTOList.stream()
                .filter(t -> !TestEntityTypeEnum.API.getCode().equals(t.getEntityType()))
                .collect(Collectors.toList());

        log.info("Api用例apiRunDTOS={},WEB用例webRunDTOS={}", JSON.toJSONString(apiRunDTOS),JSON.toJSONString(webRunDTOS));

        //webRunDTOS和apiRunDTOS同时存在肯定为串行任务必须分配一个agent
        //当web用例为空时，才执行按照api用例分发
        if(CollectionUtils.isEmpty(webRunDTOS)&&CollectionUtils.isNotEmpty(apiRunDTOS)){
            log.info("Api用例apiRunDTOS={}", JSON.toJSONString(apiRunDTOS));
            Object[] targetEngine = this.findEngine();
            if (targetEngine.length < 2) {
                return;
            }
            Integer engineMaxNum = configs.getEngineMaxTaskNum();
            String targetEngineIp = String.valueOf(targetEngine[0]);
            int targetEngineNum = Integer.parseInt(String.valueOf(targetEngine[1]));
            if (targetEngineNum >= engineMaxNum) {
                log.info("所有engine都繁忙，用例排队，caseInfo: {}", JSON.toJSONString(triggerRunDTOList));
                //设置执行记录,run_status=排队中
                this.setLogRunStatus(triggerRunDTOList);
                //更新task_case_run中的记录为排队中，只需更新runStatus字段
                this.setTaskCaseRunWait(triggerRunDTOList, RunStatusEnum.WAIT);
                //用例基本信息push到redis队列中
                redisUtils.pushListValue(RedisKeyConstant.TASK_WAIT_KEY, JSON.toJSONString(triggerRunDTOList));
                return;
            }
            log.info("分发用例到engine:{}", targetEngineIp);
            String host = String.format("http://%s:8080", targetEngine);
            String resp = HttpClientUtils.doPostJson(host + ENGINE_API_PATH, null, null, JSON.toJSONString(triggerRunDTOList));
            log.info("分发用例到engine:{}, resp: {}", targetEngineIp, resp);
            return;
        }
        //l1,无engine engine_wait_task
        //l2-无agent  engine_web_wait_task
        log.info("WEB用例webRunDTOS={}", JSON.toJSONString(webRunDTOS));
        //需要考虑agent资源
        String remoteHost = webRunDTOS.get(0).getRemoteHost();
        //没有agent资源，需要分配agent
        if(StringUtils.isBlank(remoteHost)){
            //判断是否有agent资源
            TestAgent testAgent = testAgentService.getOneByGroupStatus(1, AgentStatusEnum.FREE.getCode());
            if(testAgent == null){
                //放入engine_web_wait_task队列
                log.info("web-所有agent都繁忙，用例排队，caseInfo: {}", JSON.toJSONString(triggerRunDTOList));
                //设置执行记录,run_status=排队中
                this.setLogRunStatus(triggerRunDTOList);
                //更新task_case_run中的记录为排队中，只需更新runStatus字段
                this.setTaskCaseRunWait(triggerRunDTOList, RunStatusEnum.WAIT);
                //用例基本信息push到redis队列中
                redisUtils.pushListValue(RedisKeyConstant.TASK_WEB_WAIT_KEY, JSON.toJSONString(triggerRunDTOList));
                return;
            }

            //把出所有的用例都附上agent
            this.fillAgentHost(webRunDTOS, testAgent);
        }

        Object[] targetEngine = this.findWebEngine();
        if (targetEngine.length < 2) {
            return;
        }
        Integer engineWebMaxNum = configs.getEngineWebMaxTaskNum();
        String targetEngineIp = String.valueOf(targetEngine[0]);
        int targetEngineNum = Integer.parseInt(String.valueOf(targetEngine[1]));
        if (targetEngineNum >= engineWebMaxNum) {
            log.info("web-所有engine都繁忙，用例排队，caseInfo: {},remoteHost:{},targetEngineNum:{}", JSON.toJSONString(triggerRunDTOList), remoteHost, targetEngineNum);
            //设置执行记录,run_status=排队中
            this.setLogRunStatus(triggerRunDTOList);
            //更新task_case_run中的记录为排队中，只需更新runStatus字段
            this.setTaskCaseRunWait(triggerRunDTOList, RunStatusEnum.WAIT);
            //用例基本信息push到redis队列中
            redisUtils.pushListValue(RedisKeyConstant.TASK_WAIT_KEY, JSON.toJSONString(triggerRunDTOList));
            return;
        }
        log.info("web-分发用例到engine={},runInfo={}", targetEngineIp,JSON.toJSONString(triggerRunDTOList));
        String host = String.format("http://%s:8080", targetEngine);
        String resp = HttpClientUtils.doPostJson(host + ENGINE_API_PATH, null, null, JSON.toJSONString(triggerRunDTOList));
        log.info("web-分发用例到engine:{}, resp: {}", targetEngineIp, resp);
    }

    /** 分发用例，来源为redis中排队的用例
     * */
    @Async("runCase")
    public void distributeCaseFromRedis() {
        Object[] targetEngine = this.findEngine();
        if (targetEngine.length < 2) {
            return;
        }
        Integer engineMaxNum = configs.getEngineMaxTaskNum();
        String targetEngineIp = String.valueOf(targetEngine[0]);
        int targetEngineNum = Integer.parseInt(String.valueOf(targetEngine[1]));
        if (targetEngineNum >= engineMaxNum) {
            log.info("CaseWaitRunJob,所有engine都繁忙，继续排队");
            return;
        }
        //engine空闲，分发用例。从redis队列队首pop用例基本信息，执行
        String triggerParam = redisUtils.popListValue(RedisKeyConstant.TASK_WAIT_KEY);
        if (StringUtils.isEmpty(triggerParam)) {
            log.info("CaseWaitRunJob,用例执行排队扫描,没有排队中的任务");
            return;
        }
        log.info("CaseWaitRunJob,排队完成,分发用例到engine:{},runInfo:{}", targetEngineIp, triggerParam);
        String host = String.format("http://%s:8080", targetEngine);
        String resp = HttpClientUtils.doPostJson(host + ENGINE_API_PATH, null, null, triggerParam);
        log.info("CaseWaitRunJob,排队完成,分发用例到engine:{},runInfo:{},resp:{}", targetEngineIp, triggerParam, resp);
    }

    @Async("runCase")
    public void distributeWebCaseFromRedis() {
        //查找agent资源
        TestAgent testAgent = testAgentService.getOneByGroupStatus(1, AgentStatusEnum.FREE.getCode());
        if(testAgent == null){
            log.info("CaseWaitRunJob,web-所有agent都繁忙，用例继续排队");
            return;
        }
        //engine空闲，分发用例。从redis队列队首pop用例基本信息，执行
        String triggerParam = redisUtils.popListValue(RedisKeyConstant.TASK_WEB_WAIT_KEY);
        if (StringUtils.isEmpty(triggerParam)) {
            log.info("CaseWaitRunJob,web-用例执行排队扫描,没有排队中的任务");
            return;
        }
        List<TriggerRunDTO> triggerRunDTOs = JSON.parseArray(triggerParam, TriggerRunDTO.class);
        //把所有的用例都附上agent资源
        this.fillAgentHost(triggerRunDTOs, testAgent);

        Object[] targetEngine = this.findWebEngine();
        if (targetEngine.length < 2) {
            return;
        }
        Integer engineWebMaxNum = configs.getEngineWebMaxTaskNum();
        String targetEngineIp = String.valueOf(targetEngine[0]);
        int targetEngineNum = Integer.parseInt(String.valueOf(targetEngine[1]));
        //engine资源比较充足，基本不会在等待
        if (targetEngineNum >= engineWebMaxNum) {
            //放入engine_wait_task队列
            //设置执行记录taskCaseRunLog,run_status=排队中
            //更新task_case_run中的记录为排队中，只需更新runStatus字段
            //用例基本信息push到redis队列中
            redisUtils.pushListValue(RedisKeyConstant.TASK_WAIT_KEY, JSON.toJSONString(triggerRunDTOs));
            log.info("web-所有engine都繁忙，由engine_web_wait_task-》engine_wait_task继续排队,caseInfo: {}", JSON.toJSONString(triggerRunDTOs));
            return;
        }

        log.info("CaseWaitRunJob,web-排队完成,分发用例到engine:{},runInfo:{}", targetEngineIp, JSON.toJSONString(triggerRunDTOs));
        String host = String.format("http://%s:8080", targetEngine);
        String resp = HttpClientUtils.doPostJson(host + ENGINE_API_PATH, null, null, JSON.toJSONString(triggerRunDTOs));
        log.info("CaseWaitRunJob,web-排队完成,分发用例到engine:{},runInfo:{},resp:{}", targetEngineIp, JSON.toJSONString(triggerRunDTOs), resp);
    }

    /** 停止执行，删除排队中的用例 */
    public void stopCase(TriggerRunDTO triggerRunDTO) {
        //TODO 1.删除排队中的用例；
        // （当勾选多个用例串行执行，redis中排队为一个。当停止其中的一个或几个，无法在redis队列中匹配到这些用例，从而导致无法删除）
        //2.更新用例状态为未执行
    }

    /** 找到最空闲的执行engine */
    private Object[] findEngine() {
        //从redis获取空闲的执行engine
        Map<Object, Object> engineIpMap = redisUtils.getMapEntry(RedisKeyConstant.ENGINE_REGISTER_KEY);
        Map.Entry<Object, Object> minEngineEntry = HTestAutoUtils.getMinKey(engineIpMap);
        if (minEngineEntry == null) {
            log.error("未找到执行engine");
            return new Object[0];
        }
        String targetEngineIp = String.valueOf(minEngineEntry.getKey());
        Integer targetEngineNum = Integer.parseInt(String.valueOf(minEngineEntry.getValue()));
        log.info("目标engine:{}, 当前执行数量: {}", targetEngineIp, targetEngineNum);
        Object[] result = new Object[2];
        result[0] = targetEngineIp;
        result[1] = targetEngineNum;
        return result;
    }

    /** 找到最空闲的执行engine */
    private Object[] findWebEngine() {
        //从redis获取空闲的执行engine
        Map<Object, Object> engineIpMap = redisUtils.getMapEntry(RedisKeyConstant.ENGINE_WEB_REGISTER_KEY);
        Map.Entry<Object, Object> minEngineEntry = HTestAutoUtils.getMinKey(engineIpMap);
        if (minEngineEntry == null) {
            log.error("未找到执行web engine");
            return new Object[0];
        }
        String targetEngineIp = String.valueOf(minEngineEntry.getKey());
        Integer targetEngineNum = Integer.parseInt(String.valueOf(minEngineEntry.getValue()));
        log.info("目标web engine:{}, 当前执行数量: {}", targetEngineIp, targetEngineNum);
        Object[] result = new Object[2];
        result[0] = targetEngineIp;
        result[1] = targetEngineNum;
        return result;
    }

    /** 设置runLog执行状态为排队中 */
    private void setLogRunStatus(List<TriggerRunDTO> triggerRunDTOList) {
        if (CollectionUtils.isEmpty(triggerRunDTOList)) {
            return;
        }
        for (TriggerRunDTO triggerRunDTO : triggerRunDTOList) {
            if (CaseTypeEnum.FLOW.getCode().equals(triggerRunDTO.getCaseType()) && CollectionUtils.isEmpty(triggerRunDTO.getSubCaseList())) {
                //流程用例，且其中的子用例列表为空，跳过
                continue;
            }
            TaskCaseRunLog runLog = new TaskCaseRunLog();
            runLog.setId(triggerRunDTO.getRunLogId());
            runLog.setRunStatus(RunStatusEnum.WAIT.getCode());
            taskCaseRunLogMapper.updateByPrimaryKeySelective(runLog);
            if (CollectionUtils.isNotEmpty(triggerRunDTO.getSubCaseList())) {
                setLogRunStatus(triggerRunDTO.getSubCaseList());
            }
        }
    }

    /** 排队中的，更新task_case_run中执行状态=排队中。只需更新runStatus */
    private void setTaskCaseRunWait(List<TriggerRunDTO> triggerRunDTOList, RunStatusEnum runStatusEnum) {
        if (CollectionUtils.isEmpty(triggerRunDTOList)) {
            return;
        }
        for (TriggerRunDTO runDTO : triggerRunDTOList) {
            if (CaseTypeEnum.FLOW.getCode().equals(runDTO.getCaseType()) && CollectionUtils.isEmpty(runDTO.getSubCaseList())) {
                //流程用例，且其中的子用例列表为空，跳过
                continue;
            }
            TaskCaseRunDO taskCaseRunDO = taskCaseRunService.getByTaskIdAndCaseId(runDTO.getTaskId(), runDTO.getCaseId(),
                    runDTO.getEnv());
            if (taskCaseRunDO != null) {
                TaskCaseRunDO newTaskCaseRun = new TaskCaseRunDO();
                newTaskCaseRun.setId(taskCaseRunDO.getId());
                newTaskCaseRun.setRunStatus(runStatusEnum.getCode());
                taskCaseRunService.update(newTaskCaseRun);
            }
        }
    }

    //给所有的web用例设置agent资源
    public void fillAgentHost(List<TriggerRunDTO> triggerRunDTOList,TestAgent testAgent) {

        if (CollectionUtils.isEmpty(triggerRunDTOList)||testAgent == null) {
            return;
        }
        //为每个用例设置agent资源,
        for (TriggerRunDTO triggerRunDTO : triggerRunDTOList) {
            if (CaseTypeEnum.FLOW.getCode().equals(triggerRunDTO.getCaseType()) && CollectionUtils.isEmpty(triggerRunDTO.getSubCaseList())) {
                //流程用例，且其中的子用例列表为空，跳过
                continue;
            }
            triggerRunDTO.setRemoteHost(testAgent.getIpAddress());
            triggerRunDTO.setRemotePort(testAgent.getIpPort());

            if (CollectionUtils.isNotEmpty(triggerRunDTO.getSubCaseList())) {
                triggerRunDTO.getSubCaseList().forEach(subCase -> {
                    subCase.setRemoteHost(testAgent.getIpAddress());
                    subCase.setRemotePort(testAgent.getIpPort());
                });
            }
        }
        //更新test_agent表状态为非空闲
        testAgent.setStatus(AgentStatusEnum.BUSY.getCode());
        testAgentService.update(testAgent);
    }


}
