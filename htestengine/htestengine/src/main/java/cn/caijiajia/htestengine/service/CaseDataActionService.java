package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.htestauto.dto.enums.CaseActionType;
import cn.caijiajia.htestengine.domain.CaseDataAction;
import cn.caijiajia.htestengine.mapper.CaseDataActionMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Service
public class CaseDataActionService {

    @Resource
    private CaseDataActionMapper caseDataActionMapper;

    /** 获取前后置动作
     * @param caseId     用例ID
     * @param env        环境
     * @param actionEnum 类型
     * */
    public List<CaseDataAction> getByCaseId(Long caseId, String env, CaseActionType actionEnum) {
        Condition<CaseDataAction> condition = new Condition<>(CaseDataAction.class);
        condition.and().andEqual(CaseDataAction::getCaseId, caseId);
        condition.and().andEqual(CaseDataAction::getEnv, env);
        condition.and().andEqual(CaseDataAction::getCategory, actionEnum.getCode());
        Hints<CaseDataAction> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return caseDataActionMapper.findAllByConditionHints(condition, hints);
    }

    /** 根据主键ID查询 */
    public CaseDataAction getById(Long id) {
        return caseDataActionMapper.findByPrimaryKey(id);
    }
}
