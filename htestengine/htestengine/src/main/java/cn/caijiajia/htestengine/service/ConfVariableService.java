package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestengine.domain.ConfVariable;
import cn.caijiajia.htestengine.mapper.ConfVariableMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Service
public class ConfVariableService {

    @Resource
    private ConfVariableMapper confVariableMapper;

    public String getValue(String name) {
        ConfVariable confVariable = this.getByName(name);
        return confVariable == null ? null : confVariable.getValue();
    }

    public String getValue(Long id) {
        ConfVariable confVariable = this.getById(id);
        return confVariable == null ? null : confVariable.getValue();
    }

    private ConfVariable getByName(String name) {
        Condition<ConfVariable> condition = new Condition<>(ConfVariable.class);
        condition.and().andEqual(ConfVariable::getName, name);
        return confVariableMapper.findOne(condition);
    }

    private ConfVariable getById(Long id) {
        return confVariableMapper.findByPrimaryKey(id);
    }
}
