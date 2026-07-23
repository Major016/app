package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestengine.domain.ConfFunctionDO;
import cn.caijiajia.htestengine.domain.ConfFunctionSub;
import cn.caijiajia.htestengine.domain.ConfModuleRelation;
import cn.caijiajia.htestengine.mapper.ConfFunctionMapper;
import cn.caijiajia.htestengine.mapper.ConfFunctionSubMapper;
import cn.caijiajia.htestengine.mapper.ConfModuleRelationMapper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Service
public class ConfFunctionService {

    @Resource
    private ConfFunctionMapper confFunctionMapper;

    @Resource
    private ConfFunctionSubMapper confFunctionSubMapper;

    @Resource
    private ConfModuleRelationMapper confModuleRelationMapper;

    public ConfFunctionDO getByName(String functionName) {
        return confFunctionMapper.getByFunctionName(functionName);
    }

    public ConfFunctionDO getById(Long id) {
        return confFunctionMapper.findByPrimaryKey(id);
    }

    public List<ConfFunctionDO> getFuncsByIds(Set<Long> ids){

        if(CollectionUtils.isEmpty(ids)){
            return null;
        }
        Condition<ConfFunctionDO> condition=new Condition<>(ConfFunctionSub.class);
        condition.and().andIn(ConfFunctionDO::getId,ids);

        return confFunctionMapper.findAllByCondition(condition);


    }


    public List<ConfFunctionSub> getAllSubFuncByParentIds(List<Long> parentIds) {
        if(CollectionUtils.isEmpty(parentIds)){
            return Collections.emptyList();
        }

        Condition<ConfFunctionSub> condition = new Condition<>(ConfFunctionSub.class);
        condition.and().andIn(ConfFunctionSub::getParentId, parentIds);

        return confFunctionSubMapper.findAllByCondition(condition);
    }

    public List<ConfModuleRelation> getAllModuleRelationByCallId(Long callerId) {
        if(callerId == null){
            return Collections.emptyList();
        }

        Condition<ConfModuleRelation> condition = new Condition<>(ConfModuleRelation.class);
        condition.and().andEqual(ConfModuleRelation::getCallerId, callerId);

        return confModuleRelationMapper.findAllByCondition(condition);
    }

    public List<ConfModuleRelation> getAllModuleRelationByCallIds(Set<Long> callerIds) {
        if(CollectionUtils.isEmpty(callerIds)){
            return Collections.emptyList();
        }

        Condition<ConfModuleRelation> condition = new Condition<>(ConfModuleRelation.class);
        condition.and().andIn(ConfModuleRelation::getCallerId, callerIds);

        return confModuleRelationMapper.findAllByCondition(condition);
    }


}
