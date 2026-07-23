package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.web.*;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.ConfFieldVO;
import cn.caijiajia.htestauto.common.vo.web.StepFieldVO;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.GeneKeyTypeEnum;
import cn.caijiajia.htestauto.dto.enums.StepTypeEnum;
import cn.caijiajia.htestauto.common.vo.web.SectionStepContentVO;
import cn.caijiajia.htestauto.dto.enums.SwitchEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseDataMapper;
import cn.caijiajia.htestauto.mapper.TestSectionStepFieldMapper;
import cn.caijiajia.htestauto.mapper.TestSectionStepMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import cn.caijiajia.htestauto.utils.SqlParseUtils;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 14:15
 **/
@Service
@Slf4j
public class TestSectionStepService {
    @Autowired
    private TestSectionStepMapper testSectionStepMapper;

    @Autowired
    private ConfFieldService confFieldService;

    @Autowired
    private CaseDataMapper caseDataMapper;
    @Autowired
    private ConfKeywordService confKeywordService ;

    @Autowired
    private StepFieldService stepFieldService;

    @Autowired
    private CaseDataService caseDataService;

    @Autowired
    private TestSectionStepFieldMapper stepFieldMapper;

    @Autowired
    private CaseDataAssertService caseDataAssertService;

    public TestSectionStep getSectionStepById(Long id) {
        return testSectionStepMapper.findByPrimaryKey(id);
    }

    public SectionStepContentVO getStepContent(Long id) {
        if(id==null){
            return null;
        }
        SectionStepContentVO sectionStepContentVO = new SectionStepContentVO();
        TestSectionStep sectionStep = testSectionStepMapper.findByPrimaryKey(id);
        if(sectionStep==null){
            return null;
        }
        //实现方式：0-引用关键字、1-调用函数，2-自定义脚本
        Integer type = sectionStep.getType();
        BeanUtils.copyProperties(sectionStep,sectionStepContentVO);

        List<StepFieldVO> stepFieldVOS;

        //先直接从test_section_step_field表找关联
        //查找步骤下的所有field的value值,从test_section_step_field表找关联
        List<TestSectionStepField> testSectionStepFields = stepFieldService.getStepField(sectionStep.getId());
        stepFieldVOS = JavaBeanUtils.copyBeans(testSectionStepFields, StepFieldVO.class, (testSectionStepField, stepFieldVO) -> {
            stepFieldVO.setStepFieldId(testSectionStepField.getId());
            stepFieldVO.setFieldId(testSectionStepField.getFieldId());
            stepFieldVO.setParameterized(testSectionStepField.getParameterized());
            stepFieldVO.setValue(stepFieldVO.getValue());
            stepFieldVO.setAssertType(sectionStep.getAssertType());
            stepFieldVO.setStepId(sectionStep.getId());
            stepFieldVO.setStepName(sectionStep.getName());

            //根据key查找conf_field表的name值
            if(!type.equals(StepTypeEnum.SELF.getType())){
                ConfField confFieldById = confFieldService.getConfFieldById(testSectionStepField.getFieldId());
                if(confFieldById!=null){
                    stepFieldVO.setSource(confFieldById.getSource());
                    stepFieldVO.setSourceId(confFieldById.getSourceId());
                    stepFieldVO.setName(confFieldById.getName());
                }
            }else {
                stepFieldVO.setName(stepFieldVO.getValue());
            }
        });

        //填充StepFieldVO
        sectionStepContentVO.setStepFieldVOList(stepFieldVOS);

        if(sectionStep.getType().equals(StepTypeEnum.KEYWORD.getType())){
            if(sectionStep.getKeywordId()!=null){
                ConfKeyword confKeyword = confKeywordService.getConfKeyword(sectionStep.getKeywordId());
                sectionStepContentVO.setCommonName(confKeyword.getName()+"-"+confKeyword.getFunctionName());
                sectionStepContentVO.setKeyword(confKeyword.getName());
                //从关键字表读取代码
                sectionStepContentVO.setCodeDetail(confKeyword.getCodeDetail());
            }
        } else if (sectionStep.getType().equals(StepTypeEnum.FUNCTION.getType())) {
            //todo 查找函数名和代码
        }

        return sectionStepContentVO;
    }

    //获取步骤所有片段
    public List<SectionStepContentVO> getAllStepContentOnSectionId(Long sectionId, Integer status) {

        List<TestSectionStep> sectionSteps = findAllBySectionId(sectionId, status);
        if(CollectionUtils.isEmpty(sectionSteps)){
            return Collections.emptyList();
        }

        List<SectionStepContentVO> sectionStepContentVOS = new java.util.ArrayList<>();
        sectionSteps.stream().forEach(sectionStep -> {
            //填充每个步骤下的所有field
            SectionStepContentVO stepContent = this.getStepContent(sectionStep.getId());
            sectionStepContentVOS.add(stepContent);
        });
        return sectionStepContentVOS;
    }

    /**
     *
     * 1、变更前后，类型都相等且都为关键字或者函数且keyWord_id一样，则只需要更新step表的信息
     * 2、变更前后，类型都相等且都为关键字或者函数且keyWord_id不一样,
     *   先判断caseData表是否被引用，，否则直接清空step_field ,重新绑定step_field ，更新step表的信息
     *
     * 3、变更前后，类型都相等且都为自定义脚本 ，暂时处理为直接清空step_field ,重新绑定step_field ，更新step表的信息
     *    待定---自定义脚本需要更新吗，建议直接删除【则先根据value值做查询，若caseData有数据不允许删除param,否则该删的删，该加的加】
     * 4、变更前后，类型不相等，则直接清空step_field ,重新绑定step_field ，更新step表的信息
     *

     * @param id
     * @param req
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<String> update(Long id, EditSectionStepReq req) {

        if(id==null){
            throw new HTestAutoException("id不能为空");
        }

        //只有编辑步骤名称时，才校验
        if(req.getName()!=null){
            //步骤名称未控制100字长度，同一片段下步骤名称不得重复未控制
            TestSectionStep step = getSectionStepById(id);
            checkStepName(step.getSectionId(),req.getName(),id);
        }

        //0、查询原始记录
        TestSectionStep originalStep = this.getSectionStepById(id);
        //查询step_field
        List<TestSectionStepField> stepFields = stepFieldService.getStepField(id);
        List<String> oldStepFieldIds = stepFields.stream()
                .map(sf -> sf.getId().toString()).collect(Collectors.toList());

        TestSectionStep testSectionStep = new TestSectionStep();
        BeanUtils.copyProperties(req,testSectionStep);

        if(req.getType().equals(StepTypeEnum.SELF.getType())){
            //自定义脚本，关联关键字ID设为null
            testSectionStep.setKeywordId(null);
            testSectionStep.setKeyword("step");
            testSectionStep.setCodeDetail(req.getCodeDetail());
        }
        testSectionStep.setType(req.getType());
        testSectionStep.setId(id);
        testSectionStep.setUpdatedBy(ParameterThreadLocal.getName());

        //1、变更前后，类型都相等、都为关键字或者函数、keyword_id一样，则只需要更新step表的信息
        if(req.getType().equals(originalStep.getType())&&!req.getType().equals(StepTypeEnum.SELF.getType())
           && originalStep.getKeywordId().equals(req.getKeywordId())) {
            /*if(CollectionUtils.isNotEmpty(req.getInputParam())){
                req.getInputParam().stream()
                        .filter(param -> param.getFieldId()!=null)
                        .forEach(param -> {
                            stepFieldService.updateByStepId(id, param);
                        });
            }*/
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
            return CommonRespUtils.success("更新成功");
        }
        //2、变更前后，类型都相等、都为自定义脚本，且代码未变，则直接更新step表基本信息
        if(req.getType().equals(originalStep.getType())&&req.getType().equals(StepTypeEnum.SELF.getType())
                && Objects.equals(originalStep.getCodeDetail(),req.getCodeDetail())){
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
            return CommonRespUtils.success("更新成功");
        }
        //2、变更前后，类型都相等、都为关键字或者函数、keyWord_id不一样，判断caseData表情况，再清空step_field ,重新绑定，更新step表的信息
        //3、变更前后，类型都相等、都为自定义脚本 ，【代码没变化，则只需跟新step表的信息】判断caseData表情况，再清空step_field ,重新绑定step_field ，更新step表的信息
        //4、变更前后，类型不相等，判断caseData表情况，再清空step_field ,重新绑定，更新step表的信息

        //todo 判断caseData表是否启用，启用不可变更脚本内容
        String stepSwitch = caseDataService.getStepOrSectionSwitch(originalStep.getKey());
        log.info("stepSwitch={}", stepSwitch);
        if (SwitchEnum.ON.name().equals(stepSwitch)) {
            //从自定义、函数、关键字---》关键、函数、自定义  、自定义---》自定义除外
            if(!req.getType().equals(StepTypeEnum.SELF.getType())||!originalStep.getType().equals(StepTypeEnum.SELF.getType())){
                throw new HTestAutoException("该步骤被用例启用，请先在用例中禁用该步骤，再更新步骤引用的脚本！！");
            }else{
                //-------自定义-----------------------------
                //自定义---》自定义
                //a、如果old为空，新的codeDetail不为空则新增
                if(StringUtils.isEmpty(originalStep.getCodeDetail())&&StringUtils.isNotEmpty(req.getCodeDetail())){
                    List<String> addfieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
                    if(CollectionUtils.isNotEmpty(addfieldSet)){
                        //新增conf_field 和 step_field
                        addfieldSet.stream().forEach(field -> {
                            stepFieldService.saveSelfField(id,field);
                        });
                        testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                        return CommonRespUtils.success("更新成功");
                    }
                }

                //b.如果old不为空，则判断是否有删除、新增
                List<String> oldfieldList = stepFields.stream().map(TestSectionStepField::getValue).collect(Collectors.toList());
                List<String> addfieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
                //b-1 如果新旧相等，则不更新confField，直接保存
                if(CollectionUtils.isEqualCollection(addfieldSet,oldfieldList)){
                    testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                    return CommonRespUtils.success("更新成功");
                }
                //b-2 如果新旧不相等
                //[a] add不包含旧的field，则说明存在删除的field
//                if(!addfieldSet.containsAll(oldfieldList)&&req.getConfirmFlag()!=1){
//                    return CommonRespUtils.error("该步骤已被用例启用，本次修改存在删除的参数，请确认是否修改！！");
//                }
                //b-3 add包含旧的field，且存在新增的field 或者 add不包含旧的field,需要删除
                List<String> needAddField=new ArrayList<>();
                for (String field:addfieldSet) {
                    if(oldfieldList.contains(field)){
                        oldfieldList.remove(field);
                        continue;
                    }
                    //新增field集合
                    needAddField.add(field);
                }
                if(CollectionUtils.isNotEmpty(oldfieldList)){
                    if(req.getConfirmFlag()!=1){
                        String form="该步骤已被用例启用，本次修改存在删除的参数：%s，请确认是否修改脚本！！";
                        return CommonRespUtils.error(String.format(form,oldfieldList));
                    }
                    Map<String, Long> fieldAndIdMap = stepFields.stream()
                            .collect(Collectors.toMap(TestSectionStepField::getValue, TestSectionStepField::getId, (k1, k2) -> k1));
                    //移除本次删除的参数对应的step_field记录，和case表的参数值
                    oldfieldList.stream().forEach(field -> {
                        Long stepFieldId = fieldAndIdMap.get(field);
                        stepFieldService.deleteById(stepFieldId);
                        caseDataService.deleteDataByStepFieldIds(ImmutableList.of(stepFieldId.toString()));
                    });
                }
                //新增step_field
                if(CollectionUtils.isNotEmpty(needAddField)){
                    needAddField.stream().forEach(field->{
                        stepFieldService.saveSelfField(id,field);
                    });
                }
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
                //-------自定义------------------------------------
            }

        }

        //需要清空关联字段
        stepFieldService.deleteByStepId(id);
        //清空caseData表数据
        this.deleteCaseData(originalStep.getKey(),oldStepFieldIds);

        if(req.getType().equals(StepTypeEnum.KEYWORD.getType())){
            //todo 重新绑定关系插入step_Field表数据
            testSectionStep.setKeyword("");
            testSectionStep.setCodeDetail("");
            stepFieldService.copyStepFieldByKeyWord(id, req.getKeywordId(),req.getAssertType());
        }else if(req.getType().equals(StepTypeEnum.FUNCTION.getType())){
            //todo 重新绑定关系插入step_Field表数据
            testSectionStep.setKeyword("");
            testSectionStep.setCodeDetail("");
        } else if (req.getType().equals(StepTypeEnum.SELF.getType())) {
            //自定义脚本，关联关键字ID设为null
            testSectionStep.setKeywordId(null);
            testSectionStep.setKeyword("step");
            if(!StringUtils.isEmpty(req.getCodeDetail())){
                List<String> fieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
                if(CollectionUtils.isNotEmpty(fieldSet)){
                    //解析出所有字段，并保存到step_field表
                    fieldSet.stream().forEach(field -> {
                        stepFieldService.saveSelfField(id,field);
                    });
                }
            }
        }

        testSectionStepMapper.updateByPrimaryKey(testSectionStep);
        return CommonRespUtils.success();
    }

    /** 步骤支持更换实现方式
     *  按索引顺序匹配，不按名称，支持修改名子
     *  【支持自定义脚本改逻辑，更换实现方式，可以增加参数，已被使用的步骤不得删除参数】
     *  oldFields = [a,b,c,d]
     *  newFields = [a,b,f]
     * */
    @Transactional(rollbackFor = Exception.class)
    public CommonResp<String> switchStepField(Long id,EditSectionStepReq req) {

        if(id==null){
            throw new HTestAutoException("id不能为空");
        }

        //只有编辑步骤名称时，才校验
        if(req.getName()!=null){
            //步骤名称未控制100字长度，同一片段下步骤名称不得重复未控制
            TestSectionStep step = getSectionStepById(id);
            checkStepName(step.getSectionId(),req.getName(),id);
        }
        //1、查找原始步骤信息，前期准备工作
        //1.1、查询原始记录，得到步骤信息
        TestSectionStep originalStep = this.getSectionStepById(id);
        //1.2、查询原始步骤和field的关联信息
        List<TestSectionStepField> stepFields = stepFieldService.getStepField(id);
        List<String> oldStepFieldIds = stepFields.stream()
                .map(sf -> sf.getId().toString()).collect(Collectors.toList());

        //1.3、查找到有stepContent，省去了step_field和field表的联查
        SectionStepContentVO stepContent = getStepContent(id);
        List<StepFieldVO> originStepFieldList = stepContent.getStepFieldVOList();
        //对应关系：field_name->step_field_id
        Map<String, Long> oldFieldAndIdMap = originStepFieldList.stream().collect(Collectors.toMap(StepFieldVO::getName, StepFieldVO::getStepFieldId));

        //2、开始处理，设置新的步骤信息
        TestSectionStep testSectionStep = new TestSectionStep();
        BeanUtils.copyProperties(req,testSectionStep);

        if(req.getType().equals(StepTypeEnum.SELF.getType())){
            //自定义脚本，关联关键字ID设为null
            testSectionStep.setKeywordId(null);
            testSectionStep.setKeyword("step");
            testSectionStep.setCodeDetail(req.getCodeDetail());
        }
        testSectionStep.setType(req.getType());
        testSectionStep.setId(id);
        testSectionStep.setUpdatedBy(ParameterThreadLocal.getName());
        testSectionStep.setUpdatedAt(null);

        //当KeywordId=null时，mapper更新过滤，所以先更新
        testSectionStepMapper.updateKeywordId(testSectionStep);

        //todo 当在模板中修改步骤的类型时，同步修改本步骤在case_data_assert表中对应传值记录的来源类型（from_type）
        if(req.getAssertType()!=null && !req.getAssertType().equals(originalStep.getAssertType())){
            //一般、断言-》传值
            if(req.getAssertType()==1){
                //先删除记录，在新增传值
                caseDataAssertService.handleAssert(req.getAssertType(),oldStepFieldIds,id);
            }else{
                //传值-》一般、断言
                //直接修改fromType
                caseDataAssertService.updateFromType(req.getAssertType(),oldStepFieldIds);
            }
        }

        //3、提前处理一些特殊情况
        //3.1、变更前后，类型都相等、都为关键字或者函数、keyWord_id一样，则只需要更新step表的信息
        if(req.getType().equals(originalStep.getType())&&!req.getType().equals(StepTypeEnum.SELF.getType())
                && originalStep.getKeywordId().equals(req.getKeywordId())) {
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
            return CommonRespUtils.success("更新成功");
        }
        //3.2、变更前后，类型都相等、都为自定义脚本，且代码未变，则直接更新step表基本信息
        if(req.getType().equals(originalStep.getType())&&req.getType().equals(StepTypeEnum.SELF.getType())
                && Objects.equals(originalStep.getCodeDetail(),req.getCodeDetail())){
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
            return CommonRespUtils.success("更新成功");
        }

        //4、分情况处理
        if(req.getRelations()==null){
            throw new HTestAutoException("步骤的实现方式或实现代码发生变化，变更前后的对应关系不能为空！");
        }
        StepFieldSwitchRelation relations = req.getRelations();
        List<String> oldFields = relations.getOldFields();
        List<String> newFields = relations.getNewFields();

        //验证传值步骤不可无参数
        if(req.getAssertType()==1&&newFields.size()==0){
            throw new HTestAutoException("传值步骤不可无参数，请核查！");
        }

        //4.01、变更前后，参数个数都为0，可能是逻辑改变，直接更新step表信息
        if(oldFields.size()==newFields.size() && oldFields.size()==0 ){
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
            return CommonRespUtils.success("更新成功");
        }

        //4.02、该步骤没在用例中使用，或者未被用例启用，原始caseData数据也要删除
        String stepSwitch = caseDataService.getStepOrSectionSwitch(originalStep.getKey());
        log.info("stepSwitch={}", stepSwitch);
        //OFF直接删除原始数据
        if (SwitchEnum.OFF.name().equals(stepSwitch)) {
            //需要清空关联字段
            stepFieldService.deleteByStepId(id);
            //删除步骤字段数据
            caseDataService.deleteDataByStepFieldIds(oldStepFieldIds);
            //删除步骤断言
            if(CollectionUtils.isNotEmpty(oldStepFieldIds)){
                caseDataAssertService.deleteByCaseIdAndFromIds(null,oldStepFieldIds);
            }
            if(req.getType().equals(StepTypeEnum.KEYWORD.getType())){
                //todo 重新绑定关系插入step_Field表数据
                testSectionStep.setKeyword("");
                testSectionStep.setCodeDetail("");
                stepFieldService.copyStepFieldByKeyWord(id, req.getKeywordId(),req.getAssertType());
            }else if(req.getType().equals(StepTypeEnum.FUNCTION.getType())){
                //todo 重新绑定关系插入step_Field表数据
                testSectionStep.setKeyword("");
                testSectionStep.setCodeDetail("");
            } else if (req.getType().equals(StepTypeEnum.SELF.getType())) {
                //自定义脚本，关联关键字ID设为null
                testSectionStep.setKeywordId(null);
                testSectionStep.setKeyword("step");
                //验证传值步骤不可无参数
                if (req.getAssertType()==1&&StringUtils.isEmpty(req.getCodeDetail())){
                    throw new HTestAutoException("传值步骤不可无参数，请核查！");
                }
                if(!StringUtils.isEmpty(req.getCodeDetail())){
                    List<String> fieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
                    //验证传值步骤不可无参数
                    if(req.getAssertType()==1&&CollectionUtils.isEmpty(fieldSet)){
                        throw new HTestAutoException("传值步骤不可无参数，请核查！");
                    }
                    if(CollectionUtils.isNotEmpty(fieldSet)){
                        //解析出所有字段，并保存到step_field表
                        fieldSet.stream().forEach(field -> {
                            stepFieldService.saveSelfField(id,field);
                        });
                    }
                }
            }
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
            return CommonRespUtils.success("更新成功");
        }

        Map<String, Long> newFieldAndIdMap = null;
        //keyword（function）类型，获取field和fieldId的map
        if(!req.getType().equals(StepTypeEnum.SELF.getType())){
            List<ConfField> confFieldParam = confFieldService.getConfFieldParam(req.getType(), req.getKeywordId());
            newFieldAndIdMap = confFieldParam.stream().collect(Collectors.toMap(ConfField::getName, ConfField::getId));
        }

        //4.1、keyword（function）->keyword（function）
        if(req.getType().equals(originalStep.getType())&&!req.getType().equals(StepTypeEnum.SELF.getType())){
            //0、全部新增
            if(oldFields.size()==0&&newFields.size()!=0){
                //全部新增，添加关系
                stepFieldService.copyStepFieldByKeyWord(id, req.getKeywordId(),req.getAssertType());
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //1、全部删除
            if(newFields.size()==0&&oldFields.size()!=0){
                //判断是否被用例使用了，只要有记录，无论为paramValue为null还是为""
                List<CaseData> caseDatas = caseDataService.getCaseDataByStepFieldIds(oldStepFieldIds);

                if(CollectionUtils.isNotEmpty(caseDatas)){
                    throw new HTestAutoException(String.format("参数 %s 已被用例使用，不可删除原参数",oldFields));
                }
                //需要清空关联字段
                stepFieldService.deleteByStepId(id);
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //2、部分删除，部分新增，部分删除+部分新增
            //先验证需要的map是否异常
            if(oldFieldAndIdMap==null||oldFieldAndIdMap.isEmpty()||newFieldAndIdMap==null||newFieldAndIdMap.isEmpty()){
                throw new HTestAutoException("代码参数解析失败，检查无误后，请联系相关负责人！！");
            }

            //部分删除
            if(newFields.size()<oldFields.size()){
                //判断删除的字段，是否在用例中使用  <tt>fromIndex</tt>, inclusive, and <tt>toIndex</tt>, exclusive.
                List<String> delNames = oldFields.subList(newFields.size(), oldFields.size());
                //查询一下caseData的数据，看一下是否被使用
                for (String delName : delNames) {
                    Long stepFieldId = oldFieldAndIdMap.get(delName);
                    if(caseDataService.getCaseDataByStepFieldId(String.valueOf(stepFieldId))!=null){
                        throw new HTestAutoException(String.format("参数【%s】已被用例使用，不可删除原参数",delName));
                    }
                }
                //移除本次删除的参数对应的step_field记录，和caseData表的参数值
                delNames.stream().forEach(field -> {
                    Long stepFieldId = oldFieldAndIdMap.get(field);
                    stepFieldService.deleteById(stepFieldId);
                    caseDataService.deleteDataByStepFieldIds(ImmutableList.of(stepFieldId.toString()));
                });
            }

            //更新step_field记录表信息，旧的fieldId -> 新的fieldId
            int minSize=Math.min(oldFields.size(),newFields.size());
            for (int i = 0; i < minSize; i++) {
                String newField = newFields.get(i);
                TestSectionStepField stepField = new TestSectionStepField();
                stepField.setId(oldFieldAndIdMap.get(oldFields.get(i)));
                stepField.setFieldId(newFieldAndIdMap.get(newField));
                stepFieldService.update(stepField);
            }

            //部分新增
            if(newFields.size()>oldFields.size()){
                for (int i = oldFields.size(); i < newFields.size(); i++) {
                    String newField = newFields.get(i);
                    TestSectionStepField stepField =new TestSectionStepField();
                    stepField.setStepId(id);
                    stepField.setFieldId(newFieldAndIdMap.get(newField));
                    ConfField confField = confFieldService.getConfFieldById(newFieldAndIdMap.get(newField));

                    //根据默认值，为新增的参数初始化
                    if(confField.getValue()!=null){
                        stepField.setParameterized(0);
                        stepField.setValue(confField.getValue());
                    }else {
                        stepField.setParameterized(1);
                        stepField.setValue(confField.getName());
                    }
                    stepFieldService.save(stepField);
                }
            }

        }
        //4.2、self->self
        if(req.getType().equals(originalStep.getType())&&req.getType().equals(StepTypeEnum.SELF.getType())){
            //0、全部新增
            if(oldFields.size()==0&&newFields.size()!=0){
                //全部新增，添加关系
                //解析出所有字段，并保存到step_field表
                newFields.stream().forEach(field -> {
                    stepFieldService.saveSelfField(id,field);
                });
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //1、全部删除
            if(newFields.size()==0&&oldFields.size()!=0){
                //判断是否被用例使用了，只要有记录，无论为paramValue为null还是为""
                List<CaseData> caseDatas = caseDataService.getCaseDataByStepFieldIds(oldStepFieldIds);

                if(CollectionUtils.isNotEmpty(caseDatas)){
                    throw new HTestAutoException(String.format("参数 %s 已被用例使用，不可删除原参数",oldFields));
                }
                //需要清空关联字段
                stepFieldService.deleteByStepId(id);
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //2、部分删除，部分新增，部分删除+部分新增
            //先验证需要的map是否异常
            if(oldFieldAndIdMap==null||oldFieldAndIdMap.isEmpty()){
                throw new HTestAutoException("代码参数解析失败，检查无误后，请联系相关负责人！！");
            }

            //部分删除
            if(newFields.size()<oldFields.size()){
                //判断删除的字段，是否在用例中使用
                List<String> delNames = oldFields.subList(newFields.size(), oldFields.size());
                //查询一下caseData的数据，看一下是否被使用
                for (String delName : delNames) {
                    Long stepFieldId = oldFieldAndIdMap.get(delName);
                    if(caseDataService.getCaseDataByStepFieldId(String.valueOf(stepFieldId))!=null){
                        throw new HTestAutoException(String.format("参数【%s】已被用例使用，不可删除原参数",delName));
                    }
                }
                //移除本次删除的参数对应的step_field记录，和caseData表的参数值
                delNames.stream().forEach(field -> {
                    Long stepFieldId = oldFieldAndIdMap.get(field);
                    stepFieldService.deleteById(stepFieldId);
                    caseDataService.deleteDataByStepFieldIds(ImmutableList.of(stepFieldId.toString()));
                });
            }

            //更新step_field记录表信息，旧的value -> 新的value 自定义的没有fieldId
            int minSize=Math.min(oldFields.size(),newFields.size());
            for (int i = 0; i < minSize; i++) {
                String newField = newFields.get(i);
                TestSectionStepField stepField = new TestSectionStepField();
                stepField.setId(oldFieldAndIdMap.get(oldFields.get(i)));
                //自动义，设置value
                stepField.setFieldId(null);
                stepField.setValue(newField);
                //内置mapper 过滤null属性
                stepFieldMapper.updateFieldId(stepField);
                stepFieldService.update(stepField);
            }
            //部分新增
            if(newFields.size()>oldFields.size()){
                for (int i = oldFields.size(); i < newFields.size(); i++) {
                    TestSectionStepField stepField =new TestSectionStepField();
                    stepField.setStepId(id);
                    stepField.setParameterized(1);
                    stepField.setValue(newFields.get(i));
                    stepFieldService.save(stepField);
                }
            }

        }

        //4.3、keyword（function）->self
        if(!originalStep.getType().equals(StepTypeEnum.SELF.getType())&&req.getType().equals(StepTypeEnum.SELF.getType())){
            //0、全部新增
            if(oldFields.size()==0&&newFields.size()!=0){
                //全部新增，添加关系
                //解析出所有字段，并保存到step_field表
                newFields.stream().forEach(field -> {
                    stepFieldService.saveSelfField(id,field);
                });
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //1、全部删除
            if(newFields.size()==0&&oldFields.size()!=0){
                //判断是否被用例使用了，只要有记录，无论为paramValue为null还是为""
                List<CaseData> caseDatas = caseDataService.getCaseDataByStepFieldIds(oldStepFieldIds);

                if(CollectionUtils.isNotEmpty(caseDatas)){
                    throw new HTestAutoException(String.format("参数 %s 已被用例使用，不可删除原参数",oldFields));
                }
                //需要清空关联字段
                stepFieldService.deleteByStepId(id);
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //2、部分删除，部分新增，部分删除+部分新增
            //先验证需要的map是否异常
            if(oldFieldAndIdMap==null||oldFieldAndIdMap.isEmpty()){
                throw new HTestAutoException("代码参数解析失败，检查无误后，请联系相关负责人！！");
            }

            //部分删除
            if(newFields.size()<oldFields.size()){
                //判断删除的字段，是否在用例中使用
                List<String> delNames = oldFields.subList(newFields.size(), oldFields.size());
                //查询一下caseData的数据，看一下是否被使用
                for (String delName : delNames) {
                    Long stepFieldId = oldFieldAndIdMap.get(delName);
                    if(caseDataService.getCaseDataByStepFieldId(String.valueOf(stepFieldId))!=null){
                        throw new HTestAutoException(String.format("参数【%s】已被用例使用，不可删除原参数",delName));
                    }
                }
                //移除本次删除的参数对应的step_field记录，和caseData表的参数值
                delNames.stream().forEach(field -> {
                    Long stepFieldId = oldFieldAndIdMap.get(field);
                    stepFieldService.deleteById(stepFieldId);
                    caseDataService.deleteDataByStepFieldIds(ImmutableList.of(stepFieldId.toString()));
                });
            }

            //更新step_field记录表信息，旧的fieldId -> 新的value
            int minSize=Math.min(oldFields.size(),newFields.size());
            for (int i = 0; i < minSize; i++) {
                String newField = newFields.get(i);
                TestSectionStepField stepField = new TestSectionStepField();
                stepField.setId(oldFieldAndIdMap.get(oldFields.get(i)));
                //自动义，设置value
                stepField.setFieldId(null);
                stepField.setValue(newField);
                ////内置mapper 过滤null属性
                stepFieldMapper.updateFieldId(stepField);
                stepFieldService.update(stepField);
            }

            //部分新增
            if(newFields.size()>oldFields.size()){
                for (int i = oldFields.size(); i < newFields.size(); i++) {
                    TestSectionStepField stepField =new TestSectionStepField();
                    stepField.setStepId(id);
                    stepField.setParameterized(1);
                    stepField.setValue(newFields.get(i));
                    stepFieldService.save(stepField);
                }
            }

        }
        //4.4、self->keyword（function）
        if(originalStep.getType().equals(StepTypeEnum.SELF.getType())&&!req.getType().equals(StepTypeEnum.SELF.getType())){
            //0、全部新增
            if(oldFields.size()==0&&newFields.size()!=0){
                //全部新增，添加关系
                stepFieldService.copyStepFieldByKeyWord(id, req.getKeywordId(),req.getAssertType());
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //1、全部删除
            if(newFields.size()==0&&oldFields.size()!=0){
                //全部删除
                List<CaseData> caseDatas = caseDataService.getCaseDataByStepFieldIds(oldStepFieldIds);

                if(CollectionUtils.isNotEmpty(caseDatas)){
                    throw new HTestAutoException(String.format("参数 %s 已被用例使用，不可删除原参数",oldFields));
                }
                //需要清空关联字段
                stepFieldService.deleteByStepId(id);
                testSectionStepMapper.updateByPrimaryKey(testSectionStep);
                return CommonRespUtils.success("更新成功");
            }
            //2、部分删除，部分新增，部分删除+部分新增
            //先验证需要的map是否异常
            if(oldFieldAndIdMap==null||oldFieldAndIdMap.isEmpty()||newFieldAndIdMap==null||newFieldAndIdMap.isEmpty()){
                throw new HTestAutoException("代码参数解析失败，检查无误后，请联系相关负责人！！");
            }

            //部分删除
            if(newFields.size()<oldFields.size()){
                //判断删除的字段，是否在用例中使用<tt>fromIndex</tt>, inclusive, and <tt>toIndex</tt>, exclusive.
                List<String> delNames = oldFields.subList(newFields.size(), oldFields.size());
                //查询一下caseData的数据，看一下是否被使用
                for (String delName : delNames) {
                    Long stepFieldId = oldFieldAndIdMap.get(delName);
                    if(caseDataService.getCaseDataByStepFieldId(String.valueOf(stepFieldId))!=null){
                        throw new HTestAutoException(String.format("参数【%s】已被用例使用，不可删除原参数",delName));
                    }
                }
                //移除本次删除的参数对应的step_field记录，和caseData表的参数值
                delNames.stream().forEach(field -> {
                    Long stepFieldId = oldFieldAndIdMap.get(field);
                    stepFieldService.deleteById(stepFieldId);
                    caseDataService.deleteDataByStepFieldIds(ImmutableList.of(stepFieldId.toString()));
                });
            }

            //更新step_field记录表信息，旧的value -> 新的fieldId
            int minSize=Math.min(oldFields.size(),newFields.size());
            for (int i = 0; i < minSize; i++) {
                String newField = newFields.get(i);
                TestSectionStepField stepField = new TestSectionStepField();
                stepField.setId(oldFieldAndIdMap.get(oldFields.get(i)));
                stepField.setFieldId(newFieldAndIdMap.get(newField));
                //旧的value为自定义的参数name,需要去除，因为原始自定义一定为参数化，保持不变
                stepField.setParameterized(1);
                stepField.setValue(newField);
                stepFieldService.update(stepField);
            }

            //部分新增
            if(newFields.size()>oldFields.size()){
                for (int i = oldFields.size(); i < newFields.size(); i++) {
                    String newField = newFields.get(i);
                    TestSectionStepField stepField =new TestSectionStepField();
                    stepField.setStepId(id);
                    stepField.setFieldId(newFieldAndIdMap.get(newField));
                    ConfField confField = confFieldService.getConfFieldById(newFieldAndIdMap.get(newField));

                    //根据默认值，为新增的参数初始化
                    if(confField.getValue()!=null){
                        stepField.setParameterized(0);
                        stepField.setValue(confField.getValue());
                    }else {
                        stepField.setParameterized(1);
                        stepField.setValue(confField.getName());
                    }
                    stepFieldService.save(stepField);
                }
            }

        }
        testSectionStepMapper.updateByPrimaryKey(testSectionStep);
        return CommonRespUtils.success();
    }

    public Long save(TestSectionStep testSectionStep) {
        //todo 步骤KEY（系统生成STEP_xxxxx）
        testSectionStep.setKey(EncryptUtils.geneKey(testSectionStep.getName(), GeneKeyTypeEnum.STEP.getPrefix()));
        testSectionStep.setCreatedBy(ParameterThreadLocal.getName());
        testSectionStep.setUpdatedBy(ParameterThreadLocal.getName());
        testSectionStepMapper.save(testSectionStep);
        return testSectionStep.getId();
    }

    public  List<TestSectionStep> findAllBySectionId(Long sectionId) {
        Condition<TestSectionStep> condition = new Condition<>(TestSectionStep.class);
        condition.and().andEqual(TestSectionStep::getSectionId, sectionId);
        Hints<TestSectionStep> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return testSectionStepMapper.findAllByConditionHints(condition,hints);
    }

    public  List<TestSectionStep> findAllBySectionId(Long sectionId,Integer status) {
        Condition<TestSectionStep> condition = new Condition<>(TestSectionStep.class);
        condition.and().andEqual(TestSectionStep::getSectionId, sectionId);
        if(status!=null){
            condition.and().andEqual(TestSectionStep::getStatus, status);
        }
        Hints<TestSectionStep> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return testSectionStepMapper.findAllByConditionHints(condition,hints);
    }

    public  List<TestSectionStep> findAllBySectionIds(List<Long> sectionIds,Integer status) {
        Condition<TestSectionStep> condition = new Condition<>(TestSectionStep.class);
        condition.and().andIn(TestSectionStep::getSectionId, sectionIds);
        if(status!=null){
            condition.and().andEqual(TestSectionStep::getStatus, status);
        }
        Hints<TestSectionStep> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return testSectionStepMapper.findAllByConditionHints(condition,hints);
    }

    public  List<TestSectionStep> findAllByIds(List<Long> ids) {
        Condition<TestSectionStep> condition = new Condition<>(TestSectionStep.class);
        condition.and().andIn(TestSectionStep::getId, ids);
        Hints<TestSectionStep> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return testSectionStepMapper.findAllByConditionHints(condition,hints);
    }
    public  TestSectionStep findByPrimaryKey(Long id) {
        return testSectionStepMapper.findByPrimaryKey(id);
    }

    /**
     * 删除case_data
     * @param stepKey
     * @param stepFieldIds
     */
    public void deleteCaseData(String stepKey,List<String> stepFieldIds) {
        //1、删除步骤启用数据,所有用例的引用数据
        caseDataService.deleteDataByStepKey(stepKey,null);
        //2、删除步骤字段数据
        caseDataService.deleteDataByStepFieldIds(stepFieldIds);

    }
    public void deleteBySectionId(Long sectionId) {
        Condition<TestSectionStep> condition = new Condition<>(TestSectionStep.class);
        condition.and().andEqual(TestSectionStep::getSectionId, sectionId);
        testSectionStepMapper.delete(condition);
    }
    public void updateSectionIdByIds(List<Long> ids,Long sectionId) {
        testSectionStepMapper.updateSectionIdByIds(ids,sectionId);
    }
    public void sortStep(Long sectionId, List<Long> stepIds) {

        if(CollectionUtils.isEmpty(stepIds)||sectionId==null){
            return;
        }
        int sort=1;
        for(Long id: stepIds){
            TestSectionStep testSectionStep = new TestSectionStep();
            testSectionStep.setId(id);
            testSectionStep.setSectionId(sectionId);
            testSectionStep.setSort(sort++);
            testSectionStep.setUpdatedBy(ParameterThreadLocal.getName());
            //todo 测试一下是不是只更新了sort、sectionId、updatedBy
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
        }
    }
    /** 删除步骤基本信息，且带有用例数据和断言
     */
    public Long delete(Long id) {

        TestSectionStep sectionStep = testSectionStepMapper.findByPrimaryKey(id);

        if(sectionStep==null){
            return null;
        }
        List<TestSectionStepField> stepFields = stepFieldService.getStepField(sectionStep.getId());

        //todo CaseData中被启用吗
        String stepSwitch = caseDataService.getStepOrSectionSwitch(sectionStep.getKey());
        //步骤被模板使用不允许删除
        if(SwitchEnum.ON.name().equals(stepSwitch)){
            throw new HTestAutoException("该步骤在用例中被启用，不允许删除");
        }
        List<String> stepFieldIds = stepFields.stream()
                .map(sf -> sf.getId().toString()).collect(Collectors.toList());
        //1、删除caseData
        deleteCaseData(sectionStep.getKey(),stepFieldIds);
        //2、删除caseDatessert
        if(CollectionUtils.isNotEmpty(stepFieldIds)){
            caseDataAssertService.deleteByCaseIdAndFromIds(null,stepFieldIds);
        }
        //3、删除stepField
        stepFieldService.deleteByStepId(id);
        //4、删除step
        testSectionStepMapper.deleteByPrimaryKey(id);
        return id;
    }

    /**
     * 仅批量删除某片段下的所有步骤基本信息
     */
    public void batchDeleteStepBaseInfo(Long sectionId){

        List<TestSectionStep> steps = findAllBySectionId(sectionId);

        if(CollectionUtils.isEmpty(steps)){
            return;
        }
        steps.forEach(step->{
            //1、删除stepField
            stepFieldService.deleteByStepId(step.getId());
            //2、删除step
            testSectionStepMapper.deleteByPrimaryKey(step.getId());
        });

    }

    @Transactional(rollbackFor = Exception.class)
    public Long addTestSectionStep(AddSectionStepReq req) {
        if(req==null||req.getSectionId()==null){
            return null;
        }
        //步骤名称未控制100字长度，同一片段下步骤名称不得重复未控制
        checkStepName(req.getSectionId(),req.getName(),null);
        TestSectionStep newSectionStep = new TestSectionStep();
        newSectionStep.setSectionId(req.getSectionId());
        newSectionStep.setName(req.getName());
        newSectionStep.setType(req.getType());
        newSectionStep.setKeywordId(req.getKeywordId());
        if(req.getType().equals(StepTypeEnum.SELF.getType())){
            newSectionStep.setCodeDetail(req.getCodeDetail());
            newSectionStep.setKeyword("step");
        }
        newSectionStep.setAssertType(req.getAssertType());
        //插入位置参数
        StepPlaceParam param = StepPlaceParam.builder().posStepId(req.getPosStepId()).position(req.getPosition()).build();
        Long stepId = this.addStepByPosition(newSectionStep, param);

        //todo 如果为自定义的脚本，则需要解析保存
        if(req.getType().equals(StepTypeEnum.SELF.getType())){

            //验证传值步骤不可无参数
            if(req.getAssertType()==1&&StringUtils.isEmpty(req.getCodeDetail())){
                throw new HTestAutoException("传值步骤不可无参数，请核查！");
            }

            if(!StringUtils.isEmpty(req.getCodeDetail())){
                List<String> fieldSet = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
                //验证传值步骤不可无参数
                if(req.getAssertType()==1&&CollectionUtils.isEmpty(fieldSet)){
                    throw new HTestAutoException("传值步骤不可无参数，请核查！");
                }
                if(CollectionUtils.isNotEmpty(fieldSet)){
                    //解析出所有字段，并保存到step_field表
                    fieldSet.stream().forEach(field -> {
                        stepFieldService.saveSelfField(stepId,field);
                    });
                }
            }
        }else{
            //todo 插入step_Field表数据
            stepFieldService.copyStepFieldByKeyWord(stepId, req.getKeywordId(),req.getAssertType());
        }
        return stepId;
    }

    //步骤名称未控制100字长度，同一片段下步骤名称不得重复未控制
    private void checkStepName(Long sectionId, String stepName,Long stepId) {
        if(sectionId==null){
            return;
        }
        if(StringUtils.isBlank(stepName)){
            throw new HTestAutoException("步骤名称不能为空！");
        }

        //长度100
        if (stepName.length() > 100) {
            throw new HTestAutoException("步骤名称长度不能超过100个字符！");
        }
        //同一片段下步骤名称不得重复，步骤会移动，不建议控制
//        Condition<TestSectionStep> condition =new Condition<>(TestSectionStep.class);
//        condition.and().andEqual(TestSectionStep::getSectionId, sectionId);
//        condition.and().andEqual(TestSectionStep::getName, stepName);
//        if(stepId!=null){
//            condition.and().andNotEqual(TestSectionStep::getId, stepId);
//        }
//        if(testSectionStepMapper.findOne(condition)!=null){
//            throw new HTestAutoException("同一片段下步骤名称不得重复，请重新输入！");
//        }

    }

    @Transactional(rollbackFor = Exception.class)
    public Long copyStep(CopyStepReq req){

        //复制步骤信息查询
        TestSectionStep copyOriginStep = testSectionStepMapper.findByPrimaryKey(req.getCopyStepId());

        TestSectionStep newSectionStep = new TestSectionStep();
        BeanUtils.copyProperties(copyOriginStep,newSectionStep);
        //设置为当前片段
        newSectionStep.setSectionId(req.getSectionId());
        newSectionStep.setName("copy"+copyOriginStep.getName());
        newSectionStep.setId(null);
        //复制新增的步骤状态应为启用，与被复制的步骤状态无关
        newSectionStep.setStatus(1);
        //插入位置参数
        StepPlaceParam param = StepPlaceParam.builder().posStepId(req.getPosStepId()).position(req.getPosition()).build();
        Long newStepId = this.addStepByPosition(newSectionStep, param);
        //todo 插入step_Field表数据
        stepFieldService.copyStepField(newStepId,req.getCopyStepId());
        return newStepId;
    }
    //根据位置添加步骤 */
    public Long addStepByPosition(TestSectionStep newSectionStep, StepPlaceParam param) {

        //步骤对应的片段Id
        Long sectionId = newSectionStep.getSectionId();
        //1、步骤添加到尾部
        if(param.getPosition()==1){
            Integer maxSort = getMaxStepSort(sectionId);
            newSectionStep.setSort(maxSort+1);
            //保存
            return this.save(newSectionStep);
        }

        //2、步骤添加到指定位置
        if(param.getPosStepId()==null){
            throw new RuntimeException("插入位置的步骤ID不能为空");
        }
        //重新sort排序
        List<TestSectionStep> testSectionSteps = findAllBySectionId(sectionId);
        List<Long> stepIds = testSectionSteps.stream().map(TestSectionStep::getId).collect(Collectors.toList());

        //找到posStepId的位置
        int index = stepIds.indexOf(param.getPosStepId());
        if(index<0){
            throw new RuntimeException("插入位置的步骤ID不存在");
        }
        newSectionStep.setSort(testSectionSteps.get(index).getSort());
        for (int i = index; i < testSectionSteps.size(); i++) {
            TestSectionStep testSectionStep = testSectionSteps.get(i);
            testSectionStep.setSort(testSectionStep.getSort()+1);
            testSectionStep.setUpdatedBy(ParameterThreadLocal.getName());
            testSectionStepMapper.updateByPrimaryKey(testSectionStep);
        }
        return this.save(newSectionStep);
    }

    /** 生成步骤序号 */
    public Integer getMaxStepSort(Long sectionId) {
        List<TestSectionStep> sectionSteps = findAllBySectionId(sectionId);
        Integer maxSort=0;
        if(CollectionUtils.isNotEmpty(sectionSteps)){
            maxSort=sectionSteps.get(sectionSteps.size()-1).getSort();
        }
        return maxSort;
    }

    public boolean checkKeywordIsUse(Integer type,Long keywordId){
        Condition<TestSectionStep> condition = new Condition<>(TestSectionStep.class);
        condition.and().andEqual(TestSectionStep::getType,type);
        condition.and().andEqual(TestSectionStep::getKeywordId,keywordId);
        return testSectionStepMapper.countByCondition(condition)>0;

    }

    public List<TestSectionStep> getAllStepUseKeyWord(Integer type,Long keywordId){
        Condition<TestSectionStep> condition = new Condition<>(TestSectionStep.class);
        condition.and().andEqual(TestSectionStep::getType,type);
        condition.and().andEqual(TestSectionStep::getKeywordId,keywordId);
        return testSectionStepMapper.findAllByCondition(condition);

    }
    public List<ConfFieldVO> parseCode(EditEntityStepFieldReq req){

        if (StringUtils.isBlank(req.getCodeDetail())) {
            throw new HTestAutoException("Code不能为空!");
        }
        List<String> params = SqlParseUtils.parseExecuteParamV2(req.getCodeDetail());
        List<ConfFieldVO> confFieldList = new ArrayList<>();
        for (String param: params) {
            ConfFieldVO confFieldVO = new ConfFieldVO();
            confFieldVO.setName(param);
            confFieldList.add(confFieldVO);
        }
        return confFieldList;
    }

}
