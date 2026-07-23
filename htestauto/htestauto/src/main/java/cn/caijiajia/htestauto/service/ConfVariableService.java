package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.AddConfVariableReq;
import cn.caijiajia.htestauto.common.req.QueryConfVariableReq;
import cn.caijiajia.htestauto.common.vo.ConfVariableVO;
import cn.caijiajia.htestauto.domain.ConfVariable;
import cn.caijiajia.htestauto.dto.enums.ConfVariableTypeEnum;
import cn.caijiajia.htestauto.dto.enums.StatusEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.ConfVariableMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@Service
public class ConfVariableService {

    @Resource
    private ConfVariableMapper confVariableMapper;

    /** 查询变量详情 */
    public ConfVariableVO getById(Long id) {
        ConfVariableVO result = new ConfVariableVO();
        ConfVariable confVariable = confVariableMapper.findByPrimaryKey(id);
        BeanUtils.copyProperties(confVariable, result);
        if (ConfVariableTypeEnum.ENUM.getCode().equals(confVariable.getType())) {
            List<String> enumValues = Arrays.asList(confVariable.getValue().split(","));
            result.setEnumValues(enumValues);
        }
        return result;
    }

    /** 新增变量 */
    public Long save(AddConfVariableReq req) {
        ConfVariable confVariableLimitOne = findOneConditionHintsByName(req);
        if (Objects.nonNull(confVariableLimitOne)) {
            throw new HTestAutoException("已存在相同变量名，请勿重复添加");
        }

        ConfVariable confVariable = new ConfVariable();
        BeanUtils.copyProperties(req, confVariable);
        confVariable.setCreatedBy(ParameterThreadLocal.getName());
        confVariable.setUpdatedBy(ParameterThreadLocal.getName());
        confVariableMapper.save(confVariable);
        return confVariable.getId();
    }

    /** 根据名称模糊查询 */
    public PageInfo<ConfVariable> queryList(QueryConfVariableReq req) {
        Condition<ConfVariable> condition = new Condition<>(ConfVariable.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(ConfVariable::getName, "%" + req.getName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getFunctionName())) {
            condition.and().andLike(ConfVariable::getFunctionName, "%" + req.getFunctionName() + "%");
        }
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(ConfVariable::getType, req.getTypeList());
        }
        if (CollectionUtils.isNotEmpty(req.getNatureList())) {
            condition.and().andIn(ConfVariable::getNature, req.getNatureList());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(ConfVariable::getStatus, req.getStatusList());
        }
        if (CollectionUtils.isNotEmpty(req.getCreateUserList())) {
            condition.and().andIn(ConfVariable::getCreatedBy, req.getCreateUserList());
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            condition.and().andEqual(ConfVariable::getUpdatedBy, req.getUpdatedBy());
        }
        Hints<ConfVariable> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<ConfVariable> confVariableList = confVariableMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtils.buildPageResult(confVariableList);
    }

    /** 删除,status标记为0 */
    public void deleteById(Long id) {
        ConfVariable confVariable = new ConfVariable();
        confVariable.setId(id);
        confVariable.setStatus(StatusEnum.INVALID.getCode());
        confVariableMapper.updateByPrimaryKey(confVariable);
    }

    public void update(Long id, AddConfVariableReq req) {
        ConfVariable oldConfVariable = confVariableMapper.findByPrimaryKey(id);
        // 1、变量名修改前后不一致
        if (Objects.nonNull(oldConfVariable) && !req.getName().equals(oldConfVariable.getName())) {
            // 2、判断是否已存在相同变量名
            if (Objects.nonNull(findOneConditionHintsByName(req))) {
                throw new HTestAutoException("已存在相同变量名，请勿重复添加");
            }
        }
        ConfVariable confVariable = new ConfVariable();
        BeanUtils.copyProperties(req, confVariable);
        confVariable.setId(id);
        confVariable.setUpdatedBy(ParameterThreadLocal.getName());
        confVariableMapper.updateByPrimaryKey(confVariable);
    }

    private ConfVariable findOneConditionHintsByName(AddConfVariableReq req) {
        Condition<ConfVariable> condition = new Condition<>(ConfVariable.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andEqual(ConfVariable::getName, req.getName());
        }
        return confVariableMapper.findOne(condition);
    }
}
