package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestauto.dto.contant.RedisKeyConstant;
import cn.caijiajia.htestauto.dto.enums.AgentStatusEnum;
import cn.caijiajia.htestauto.dto.enums.CaseTypeEnum;
import cn.caijiajia.htestengine.comp.RedisUtils;
import cn.caijiajia.htestengine.core.ExecuteService;
import cn.caijiajia.htestengine.domain.TestAgent;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/20
 */
@Service
@Slf4j
public class AutoPullWaitQueueService implements ApplicationContextAware {

    private ApplicationContext applicationContext;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private TestAgentService testAgentService;

    @Resource
    private TaskCaseRunLogService taskCaseRunLogService;


    /** 本engine执行完成，自动从排队队列中拉取 */
    public void autoPullWaitQueue() {
        //TASK_WAIT_KEY队列中的任务：1、api用例  2、分配了agent资源的web用例
        Long waitQueueSize = redisUtils.getListSize(RedisKeyConstant.TASK_WAIT_KEY);
        if (waitQueueSize <= 0) {
            log.info("engine主动拉取排队队列,没有排队中的任务");
            //----问题是，得等 TASK_WAIT_KEY 队列的任务执行完成
            pullWebCaseTask();
            //----
            return;
        }
        String triggerParam = redisUtils.popListValue(RedisKeyConstant.TASK_WAIT_KEY);
        if (StringUtils.isEmpty(triggerParam)) {
            log.info("engine主动拉取排队队列,没有排队中的任务");
            //----
            pullWebCaseTask();
            //----
            return;
        }
        ExecuteService executeService = applicationContext.getBean(ExecuteService.class);
        List<TriggerRunDTO> triggerRunDTO = JSON.parseArray(triggerParam, TriggerRunDTO.class);

        //todo 执行前需要把run_log由 wait->not_run
        taskCaseRunLogService.reSetLogRunStatus(triggerRunDTO);
        log.info("engine执行完成,主动拉取排队队列");
        executeService.executeCase(triggerRunDTO);
    }

    public void pullWebCaseTask() {
        //查找agent资源
        TestAgent testAgent = testAgentService.getOneByGroupStatus(1, AgentStatusEnum.FREE.getCode());
        if(testAgent == null){
            log.info("autoPullWaitQueue,web-所有agent都繁忙，用例继续排队");
            return;
        }
        //engine空闲，分发用例。从redis队列队首pop用例基本信息，执行
        String triggerParam = redisUtils.popListValue(RedisKeyConstant.TASK_WEB_WAIT_KEY);
        if (StringUtils.isEmpty(triggerParam)) {
            log.info("autoPullWaitQueue,web-用例执行排队扫描,没有排队中的任务");
            return;
        }
        List<TriggerRunDTO> triggerRunDTOs = JSON.parseArray(triggerParam, TriggerRunDTO.class);
        //把所有的用例都附上agent资源
        this.fillAgentHost(triggerRunDTOs, testAgent);

        ExecuteService executeService = applicationContext.getBean(ExecuteService.class);
        log.info("autoPullWaitQueue,engine执行完成,主动拉取TASK_WEB_WAIT_KEY排队队列,triggerRunDTOs={}", JSON.toJSONString(triggerRunDTOs));

        //todo 执行前需要把run_log由 wait->not_run
        taskCaseRunLogService.reSetLogRunStatus(triggerRunDTOs);

        executeService.executeCase(triggerRunDTOs);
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

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
