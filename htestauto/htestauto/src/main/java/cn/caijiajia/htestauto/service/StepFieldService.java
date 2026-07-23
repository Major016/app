package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.web.EditSectionStepReq;
import cn.caijiajia.htestauto.common.req.web.EditStepFieldReq;
import cn.caijiajia.htestauto.common.req.web.StepFieldSwitchRelation;
import cn.caijiajia.htestauto.domain.ConfField;
import cn.caijiajia.htestauto.domain.TestSectionStep;
import cn.caijiajia.htestauto.domain.TestSectionStepField;
import cn.caijiajia.htestauto.dto.enums.ConfFieldSourceEnum;
import cn.caijiajia.htestauto.dto.enums.StepTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.TestSectionStepFieldMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/24 10:36
 **/
@Service
@Slf4j
public class StepFieldService {

    @Autowired
    private TestSectionStepFieldMapper stepFieldMapper;

    @Autowired
    private ConfFieldService confFieldService;

    @Autowired
    private TestSectionStepService stepService;


    public List<TestSectionStepField> getStepField(Long stepId){
        Condition<TestSectionStepField> condition=new Condition<>(TestSectionStepField.class);
        condition.and().andEqual(TestSectionStepField::getStepId,stepId);
        return stepFieldMapper.findAllByCondition(condition);
    }
    public TestSectionStepField getStepField(Long stepId,Long fieldId){
        Condition<TestSectionStepField> condition=new Condition<>(TestSectionStepField.class);
        condition.and().andEqual(TestSectionStepField::getStepId,stepId);
        condition.and().andEqual(TestSectionStepField::getFieldId,fieldId);

        return stepFieldMapper.findOne(condition);
    }

    public TestSectionStepField getStepFieldById(Long id){
        return stepFieldMapper.findByPrimaryKey(id);
    }

    public void save(Long stepId, ConfField confField){
        TestSectionStepField stepField =new TestSectionStepField();
        stepField.setStepId(stepId);
        stepField.setFieldId(confField.getId());
        stepField.setParameterized(1);
        stepField.setValue(confField.getName());
        stepField.setCreatedBy(ParameterThreadLocal.getName());
        stepField.setUpdatedBy(ParameterThreadLocal.getName());
        stepFieldMapper.save(stepField);
    }

    public void saveSelfField(Long stepId, String field) {

        TestSectionStepField stepField = new TestSectionStepField();
        stepField.setStepId(stepId);
        //生成唯一key
        //stepField.setFieldId(EncryptUtils.geneKey(stepField.getValue(), GeneKeyTypeEnum.SELF.getPrefix()));
        stepField.setParameterized(1);
        stepField.setValue(field);
        stepField.setCreatedBy(ParameterThreadLocal.getName());
        stepField.setUpdatedBy(ParameterThreadLocal.getName());
        stepFieldMapper.save(stepField);
    }

    public void copyStepField(Long stepId, Long copyStepId){
        List<TestSectionStepField> copyStepFields = getStepField(copyStepId);
        if(CollectionUtils.isEmpty(copyStepFields)){
            return;
        }
        copyStepFields.forEach(item->{
            TestSectionStepField stepField =new TestSectionStepField();
            BeanUtils.copyProperties(item,stepField);
            stepField.setId(null);
            stepField.setStepId(stepId);
            stepField.setCreatedBy(ParameterThreadLocal.getName());
            stepField.setUpdatedBy(ParameterThreadLocal.getName());
            stepFieldMapper.save(stepField);
        });
    }

    /**
     * 关键字中参数默认值非空的，步骤初始化为【参数化=否】，value=参数默认值
     * 关键字中参数默认值为空的，步骤初始化为【参数化=是】，value=参数名
     * @param stepId
     * @param keyWordId
     */
    public void copyStepFieldByKeyWord(Long stepId,Long keyWordId,Integer assertType){

        //根据关键字id获取field
        List<ConfField> confFields = confFieldService.getConfFieldParam(ConfFieldSourceEnum.KEYWORD.getSource(), keyWordId);

        if(assertType==1&&CollectionUtils.isEmpty(confFields)){
            throw new HTestAutoException("传值步骤不可无参数，请核查！");
        }

        confFields.forEach(item->{
            TestSectionStepField stepField =new TestSectionStepField();
            stepField.setStepId(stepId);
            stepField.setFieldId(item.getId());
            //初始化为参数化，value为参数名-》改为默认值
            if(item.getValue()!=null){
                stepField.setParameterized(0);
                stepField.setValue(item.getValue());
            }else {
                stepField.setParameterized(1);
                stepField.setValue(item.getName());
            }
            //stepField.setParameterized(1);
            //stepField.setValue(item.getName());
            stepField.setCreatedBy(ParameterThreadLocal.getName());
            stepField.setUpdatedBy(ParameterThreadLocal.getName());
            stepFieldMapper.save(stepField);
        });

    }

    public void update(Long id, EditStepFieldReq req){
        //根据id查询step_field表
        TestSectionStepField field = stepFieldMapper.findByPrimaryKey(id);
        if(field==null){
            return;
        }
        TestSectionStep step = stepService.findByPrimaryKey(field.getStepId());
        if(StepTypeEnum.SELF.getType().equals(step.getType())){
            throw new HTestAutoException("自定义脚本不支持修改参数列表！");
        }

        TestSectionStepField stepField = new TestSectionStepField();
        stepField.setId(id);
        if(req.getParameterized()!=null){
            stepField.setParameterized(req.getParameterized());
        }
        if(StringUtils.isNotEmpty(req.getValue())){
            stepField.setValue(req.getValue());
        }
        stepFieldMapper.updateByPrimaryKey(stepField);
    }
    public void updateByStepId(Long StepId,EditStepFieldReq req){
        TestSectionStepField stepField = getStepField(StepId, req.getFieldId());
        if(stepField==null){
            return;
        }
        stepField.setId(stepField.getId());
        if(req.getParameterized()!=null){
            stepField.setParameterized(req.getParameterized());
        }
        if(StringUtils.isNotEmpty(req.getValue())){
            stepField.setValue(req.getValue());
        }
        stepFieldMapper.updateByPrimaryKey(stepField);
    }

    public void deleteByStepId(Long stepId){
        Condition<TestSectionStepField> condition=new Condition<>(TestSectionStepField.class);
        condition.and().andEqual(TestSectionStepField::getStepId,stepId);
        stepFieldMapper.delete(condition);
    }

    public void batchDeleteByStepIds(List<Long> stepIds){
        Condition<TestSectionStepField> condition=new Condition<>(TestSectionStepField.class);
        condition.and().andIn(TestSectionStepField::getStepId,stepIds);
        stepFieldMapper.delete(condition);
    }

    public void deleteById(Long id){
        Condition<TestSectionStepField> condition=new Condition<>(TestSectionStepField.class);
        condition.and().andEqual(TestSectionStepField::getId,id);
        stepFieldMapper.delete(condition);
    }

    public void update(TestSectionStepField stepField){
        stepField.setUpdatedAt(null);
        stepField.setUpdatedBy(ParameterThreadLocal.getName());
        stepFieldMapper.updateByPrimaryKey(stepField);
    }

    public void save(TestSectionStepField stepField) {
        stepField.setCreatedBy(ParameterThreadLocal.getName());
        stepField.setUpdatedBy(ParameterThreadLocal.getName());
        stepFieldMapper.save(stepField);
    }


    public void updateStepField(EditSectionStepReq req,TestSectionStep oldStep, StepFieldSwitchRelation relations) {

        //调整参数
        if(!StepTypeEnum.SELF.getType().equals(req.getType())){
            //查找newFields对应的conf_field_id
            List<ConfField> confFieldParam = confFieldService.getConfFieldParam(StepTypeEnum.getEnum(req.getType()).getType(), req.getKeywordId());
            Map<String, Long> nameIdMap = confFieldParam.stream()
                    .collect(Collectors.toMap(ConfField::getName, ConfField::getId, (v1, v2) -> v1));
            List<Long> newFieldIds = relations.getNewFields().stream().map(fieldName -> nameIdMap.get(fieldName)).collect(Collectors.toList());
            relations.setNewFieldIds(newFieldIds);
        }
        if(!StepTypeEnum.SELF.getType().equals(oldStep.getType())){
            //查找oldFields对应的conf_field_id
            List<ConfField> confFieldParamOld = confFieldService.getConfFieldParam(StepTypeEnum.getEnum(oldStep.getType()).getType(), oldStep.getKeywordId());
            Map<String, Long> nameIdMapOld = confFieldParamOld.stream()
                    .collect(Collectors.toMap(ConfField::getName, ConfField::getId, (v1, v2) -> v1));
            List<Long> oldFieldIds = relations.getOldFields().stream().map(fieldName -> nameIdMapOld.get(fieldName)).collect(Collectors.toList());
            relations.setOldFieldIds(oldFieldIds);
        }

        //1、查询旧的字段
        List<TestSectionStepField> oldStepFields = getStepField(oldStep.getId());

        if(CollectionUtils.isEmpty(oldStepFields)){
            return;
        }

        List<Long> oldFieldIds = relations.getOldFieldIds();
        List<String> oldFields = relations.getOldFields();
        List<String> newFields = relations.getNewFields();
        List<Long> newFieldIds = relations.getNewFieldIds();

        //2、oldStep是关键字、函数
        if(!StepTypeEnum.SELF.getType().equals(oldStep.getType())){
            //2.1 newStep是关键字、函数
            if(!StepTypeEnum.SELF.getType().equals(req.getType())){
                oldStepFields.forEach(item->{
                    Long oldId = item.getFieldId();
                    Long newId = newFieldIds.get(oldFieldIds.indexOf(oldId));
                    item.setFieldId(newId);
                    if(item.getParameterized()==1){
                        item.setValue(newFields.get(oldFieldIds.indexOf(oldId)));
                    }
                    stepFieldMapper.updateByPrimaryKey(item);
                });
            }else {
                //2.2 newStep是自定义
                oldStepFields.forEach(item->{
                    Long oldId = item.getFieldId();
                    item.setValue(newFields.get(oldFieldIds.indexOf(oldId)));
                    item.setFieldId(null);
                    stepFieldMapper.updateByPrimaryKey(item);
                });
            }
        }else {
            //3、oldStep是自定义
            //3.1 newStep是关键字、函数
            if(!StepTypeEnum.SELF.getType().equals(req.getType())){

                oldStepFields.forEach(item->{
                    String oldValue = item.getValue();
                    Long newId = newFieldIds.get(oldFields.indexOf(oldValue));
                    item.setFieldId(newId);
                    if(item.getParameterized()==1){
                        item.setValue(newFields.get(oldFields.indexOf(oldValue)));
                    }
                    stepFieldMapper.updateByPrimaryKey(item);
                });
            }else {
                //3.2 newStep是自定义
                oldStepFields.forEach(item->{
                    String oldValue = item.getValue();
                    item.setValue(newFields.get(oldFields.indexOf(oldValue)));
                    item.setFieldId(null);
                    stepFieldMapper.updateByPrimaryKey(item);
                });

            }
        }

    }


}
