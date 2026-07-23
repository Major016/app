package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.domain.CaseDataScript;
import cn.caijiajia.htestauto.mapper.CaseDataScriptMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/3/19
 */
@Service
public class CaseDataScriptService {

    @Resource
    private CaseDataScriptMapper caseDataScriptMapper;

    public Long add(CaseDataScript caseDataScript) {
        caseDataScriptMapper.save(caseDataScript);
        return caseDataScript.getId();
    }

    public void update(CaseDataScript caseDataScript) {
        caseDataScriptMapper.updateByPrimaryKey(caseDataScript);
    }

    /** 根据用例ID和环境查询SQL脚本 */
    public CaseDataScript getByCaseId(Long caseId, String env) {
        Condition<CaseDataScript> condition = new Condition<>(CaseDataScript.class);
        condition.and().andEqual(CaseDataScript::getCaseId, caseId);
        condition.and().andEqual(CaseDataScript::getEnv, env);
        return caseDataScriptMapper.findOne(condition);
    }

    /** 根据用例ID和环境删除 */
    public void deleteByCaseId(Long caseId, String env) {
        Condition<CaseDataScript> condition = new Condition<>(CaseDataScript.class);
        condition.and().andEqual(CaseDataScript::getCaseId, caseId);
        if (StringUtils.isNotEmpty(env)) {
            condition.and().andEqual(CaseDataScript::getEnv, env);
        }
        caseDataScriptMapper.delete(condition);
    }
}
