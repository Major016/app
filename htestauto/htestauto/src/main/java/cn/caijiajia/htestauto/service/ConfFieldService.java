package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;

import cn.caijiajia.htestauto.common.req.web.AddConfFieldReq;
import cn.caijiajia.htestauto.domain.ConfField;

import cn.caijiajia.htestauto.domain.ConfKeyword;
import cn.caijiajia.htestauto.dto.enums.GeneKeyTypeEnum;
import cn.caijiajia.htestauto.mapper.ConfFieldMapper;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 11:17
 **/
@Service
@Slf4j
public class ConfFieldService {

    @Autowired
    private ConfFieldMapper confFieldMapper;


    public Long saveConfField(ConfField confField) {
        //生成唯一key
        confField.setKey(EncryptUtils.geneKey(confField.getName(), GeneKeyTypeEnum.FIELD.getPrefix()));
        confField.setCreatedBy(ParameterThreadLocal.getName());
        confField.setUpdatedBy(ParameterThreadLocal.getName());
        confFieldMapper.save(confField);
        return confField.getId();
    }

    public List<ConfField> getConfFieldParam(Integer source, Long sourceId) {
        Condition<ConfField> condition = new Condition<>(ConfField.class);
        condition.and().andEqual(ConfField::getSource, source);
        condition.and().andEqual(ConfField::getSourceId, sourceId);
        return confFieldMapper.findAllByCondition(condition);
    }

    public ConfField getConfFieldById(Long id) {
        if(id==null) return null;
        return confFieldMapper.findByPrimaryKey(id);
    }

    public void deleteBySourceAndName(Integer source,Long sourceId,String field) {
        Condition<ConfField> condition = new Condition<>(ConfField.class);
        condition.and().andEqual(ConfField::getSource, source);
        condition.and().andEqual(ConfField::getSourceId, sourceId);
        if(StringUtils.isNotEmpty(field)){
            condition.and().andEqual(ConfField::getName, field);
        }

        confFieldMapper.delete(condition);

    }

    public void update(ConfField confField) {
        confField.setUpdatedBy(ParameterThreadLocal.getName());
        confFieldMapper.updateByPrimaryKey(confField);
    }

}
