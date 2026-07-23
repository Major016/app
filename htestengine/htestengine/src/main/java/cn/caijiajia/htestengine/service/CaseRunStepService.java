package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.mapper.CaseRunStepMapper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@Service
public class CaseRunStepService {

    @Resource
    private CaseRunStepMapper caseRunStepMapper;

    /** 保存执行步骤 */
    public void save(CaseRunStep caseRunStep) {
        caseRunStepMapper.save(caseRunStep);
    }

    public CaseRunStep getById(Long id) {
        return caseRunStepMapper.findByPrimaryKey(id);
    }


    public CaseRunStep getByRunLogIdAndType(Long runLogId, Integer type) {
        Condition<CaseRunStep> condition = new Condition<>(CaseRunStep.class);
        condition.and().andEqual(CaseRunStep::getRunLogId, runLogId);
        condition.and().andEqual(CaseRunStep::getType, type);
        return caseRunStepMapper.findOne(condition);
    }

    public CaseRunStep getLastOneByRunLogIdAndType(Long runLogId, Integer type) {
        Condition<CaseRunStep> condition = new Condition<>(CaseRunStep.class);
        condition.and().andEqual(CaseRunStep::getRunLogId, runLogId);
        condition.and().andEqual(CaseRunStep::getType, type);
        Hints<CaseRunStep> hints=new Hints<>();
        hints.addSort(CaseRunStep::getId, Direction.DESC);
        List<CaseRunStep> runSteps = caseRunStepMapper.findAllByConditionHints(condition, hints);
        return CollectionUtils.isNotEmpty(runSteps)? runSteps.get(0):null;
    }

    public void update(CaseRunStep caseRunStep) {
        caseRunStepMapper.updateByPrimaryKey(caseRunStep);
    }

}
