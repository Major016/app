package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.dto.TriggerRunDTO;
import cn.caijiajia.htestengine.domain.AiGenerateFuzzingReqDO;
import cn.caijiajia.htestengine.dto.execute.ExecuteLastMetaDTO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.mapper.AiGenerateFuzzingReqMapper;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/2/20 14:54
 **/
@Service
public class AiGenerateFuzzingReqService {
    @Autowired
    private AiGenerateFuzzingReqMapper aiGenerateFuzzingReqMapper;

    public String getLastFuzzingId(ExecuteLastMetaDTO paramDTO) {
       return getLastFuzzingId(paramDTO.getRunLogId(),paramDTO.getTaskId(),paramDTO.getCaseId(),paramDTO.getFuzzingId());
    }

    public String getLastFuzzingId(Long runLogId,Long taskId,Long caseId,String fuzzingId){
        Condition<AiGenerateFuzzingReqDO> condition = new Condition<>(AiGenerateFuzzingReqDO.class);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getRunLogId, runLogId);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getTaskId, taskId);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getCaseId, caseId);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getFuzzingId, fuzzingId);
        AiGenerateFuzzingReqDO aiGenerateFuzzingReqDO = aiGenerateFuzzingReqMapper.findOne(condition);
        if(aiGenerateFuzzingReqDO == null){
            throw new HTestEngineException("当前用例的AI生成结果不存在,请联系管理员");
        }

        //获取last_id的FuzzingId

        if(aiGenerateFuzzingReqDO.getLastId() != null && aiGenerateFuzzingReqDO.getLastId() !=-1){
            condition = new Condition<>(AiGenerateFuzzingReqDO.class);
            condition.and().andEqual(AiGenerateFuzzingReqDO::getId, aiGenerateFuzzingReqDO.getLastId());
            AiGenerateFuzzingReqDO lastAiGenerateFuzzingReq = aiGenerateFuzzingReqMapper.findOne(condition);
            if(lastAiGenerateFuzzingReq == null){
                throw new HTestEngineException("上一条AI生成请求数据不存在,请联系管理员!");
            }
            return lastAiGenerateFuzzingReq.getFuzzingId();
        }
        if(aiGenerateFuzzingReqDO.getLastId() == -1){
            //-1代表为第一条对照数据，基准数据
            return "-1";
        }

        return null;

    }
    public void update(AiGenerateFuzzingReqDO updateData){
        aiGenerateFuzzingReqMapper.updateByPrimaryKey(updateData);
    }

    public AiGenerateFuzzingReqDO findOne(Long runLogId,Long taskId,Long caseId,String fuzzingId,Integer status){
        Condition<AiGenerateFuzzingReqDO> condition = new Condition<>(AiGenerateFuzzingReqDO.class);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getRunLogId, runLogId);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getTaskId, taskId);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getCaseId, caseId);
        if(StringUtils.isNotEmpty(fuzzingId)){
            condition.and().andEqual(AiGenerateFuzzingReqDO::getFuzzingId, fuzzingId);
        }
        if(status!=null){
            condition.and().andEqual(AiGenerateFuzzingReqDO::getStatus, status);
        }
        AiGenerateFuzzingReqDO aiGenerateFuzzingReqDO = aiGenerateFuzzingReqMapper.findOne(condition);

        return aiGenerateFuzzingReqDO;
    }

    public void insertBaseCase(TriggerRunDTO paramDTO) {
        AiGenerateFuzzingReqDO aiGenerateFuzzingReq = new AiGenerateFuzzingReqDO();
        aiGenerateFuzzingReq.setTaskId(paramDTO.getTaskId());
        aiGenerateFuzzingReq.setFuzzingId(UUID.randomUUID().toString());
        aiGenerateFuzzingReq.setCaseId(paramDTO.getCaseId());
        aiGenerateFuzzingReq.setRunLogId(paramDTO.getRunLogId());
        aiGenerateFuzzingReq.setLastId(-1L);
        aiGenerateFuzzingReq.setStatus(1);
        aiGenerateFuzzingReqMapper.save(aiGenerateFuzzingReq);
    }

    public AiGenerateFuzzingReqDO findBaseCase(Long runLogId,Long taskId,Long caseId,Integer status, Integer lastId){

        Condition<AiGenerateFuzzingReqDO> condition = new Condition<>(AiGenerateFuzzingReqDO.class);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getRunLogId, runLogId);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getTaskId, taskId);
        condition.and().andEqual(AiGenerateFuzzingReqDO::getCaseId, caseId);
        if (lastId != null) {
            condition.and().andEqual(AiGenerateFuzzingReqDO::getLastId, lastId);
        }
        condition.and().andEqual(AiGenerateFuzzingReqDO::getStatus, status);
        AiGenerateFuzzingReqDO aiGenerateFuzzingReqDO = aiGenerateFuzzingReqMapper.findOne(condition);

        return aiGenerateFuzzingReqDO;
    }
}
