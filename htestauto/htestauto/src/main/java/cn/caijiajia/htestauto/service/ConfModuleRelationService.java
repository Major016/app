package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.domain.ConfModuleRelation;
import cn.caijiajia.htestauto.mapper.ConfModuleRelationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/12 15:21
 **/

@Service
@Slf4j
public class ConfModuleRelationService {

    @Resource
    private ConfModuleRelationMapper confModuleRelationMapper;


    public void save(ConfModuleRelation relation) {
        relation.setUpdatedBy(ParameterThreadLocal.getName());
        confModuleRelationMapper.save(relation);

    }

    public void update(ConfModuleRelation relation){
        confModuleRelationMapper.updateByPrimaryKey(relation);

    }

    public void deleteByCallerIdAndModuleId(Long callerId, Long moduleId) {

        Condition<ConfModuleRelation> condition=new Condition<>(ConfModuleRelation.class);
        condition.and().andEqual(ConfModuleRelation::getCallerId,callerId)
                .andEqual(ConfModuleRelation::getModuleId,moduleId);

        confModuleRelationMapper.delete(condition);

    }

    public ConfModuleRelation getOneRelation(Long callerId, Long moduleId) {

        Condition<ConfModuleRelation> condition=new Condition<>(ConfModuleRelation.class);
        condition.and().andEqual(ConfModuleRelation::getCallerId,callerId)
                .andEqual(ConfModuleRelation::getModuleId,moduleId);

        return confModuleRelationMapper.findOne(condition);
    }

    public List<ConfModuleRelation> getAllModuleRelationByCallId(Long callerId) {
        if(callerId == null){
            return Collections.emptyList();
        }

        Condition<ConfModuleRelation> condition = new Condition<>(ConfModuleRelation.class);
        condition.and().andEqual(ConfModuleRelation::getCallerId, callerId);

        return confModuleRelationMapper.findAllByCondition(condition);
    }

    public List<ConfModuleRelation> getAllModuleRelationByModuleId(Long moduleId) {
        if(moduleId == null){
            return Collections.emptyList();
        }

        Condition<ConfModuleRelation> condition = new Condition<>(ConfModuleRelation.class);
        condition.and().andEqual(ConfModuleRelation::getModuleId, moduleId);

        return confModuleRelationMapper.findAllByCondition(condition);
    }

    
}
