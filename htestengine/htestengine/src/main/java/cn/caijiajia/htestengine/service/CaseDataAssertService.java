package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.htestauto.dto.enums.CaseAssertTypeEnum;
import cn.caijiajia.htestengine.domain.CaseDataAssert;
import cn.caijiajia.htestengine.mapper.CaseDataAssertMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/20
 */
@Service
public class CaseDataAssertService {

    @Resource
    private CaseDataAssertMapper caseDataAssertMapper;

    /** 根据用例ID和环境查询
     * @param caseId 用例ID
     * @param env    环境
     * @param typeEnum 类型
     * */
    public List<CaseDataAssert> getByCaseId(Long caseId, String env, CaseAssertTypeEnum typeEnum) {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andEqual(CaseDataAssert::getCaseId, caseId);
        condition.and().andEqual(CaseDataAssert::getEnv, env);
        if (typeEnum != null) {
            condition.and().andEqual(CaseDataAssert::getType, typeEnum.getCode());
        }
        Hints<CaseDataAssert> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return caseDataAssertMapper.findAllByConditionHints(condition, hints);
    }

    public CaseDataAssert getById(Long id) {
        return caseDataAssertMapper.findByPrimaryKey(id);
    }
}
