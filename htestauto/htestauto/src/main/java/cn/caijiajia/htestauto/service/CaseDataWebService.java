package cn.caijiajia.htestauto.service;

import cn.caijiajia.htestauto.common.req.web.EntityStatusTurnReq;
import cn.caijiajia.htestauto.common.req.web.SwapParamReq;
import cn.caijiajia.htestauto.common.vo.web.SectionStepContentVO;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.enums.EnvEnum;
import cn.caijiajia.htestauto.dto.enums.StepAssertTypeEnum;
import cn.caijiajia.htestauto.dto.enums.SwitchEnum;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseInfoMapper;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/27 14:15
 **/
@Service
public class CaseDataWebService {
    @Resource
    private CaseDataService caseDataService;
    @Resource
    private CaseInfoMapper caseInfoMapper;
    @Resource
    private TestEntityService testEntityService;
    @Resource
    private TestSectionService sectionService;
    @Resource
    private TestSectionStepService stepService;

    @Resource
    private StepFieldService stepFieldService;

    @Resource
    private CaseDataAssertService caseDataAssertService;

    public TestEntityContentVO getWebCaseData(Long caseId, String env,Integer flag){

        CaseInfoDO caseInfoDO = caseInfoMapper.getById(caseId);

        //获取测试模板内容
        String entityId = caseInfoDO.getEntityId();
        if(entityId == null){
            return null;
        }
        //得到模板-片段-步骤-field信息，同时过滤了禁用状态的片段、步骤
        TestEntityContentVO entityContentVO = testEntityService.getEntityContentFilterStatus(entityId);

        //填充测试用例数据和启用状态
        List<CaseData> caseDataList = caseDataService.getByCaseId(caseId, env);
        //数据为空，直接返回
        if(CollectionUtils.isEmpty(caseDataList)){
            return entityContentVO;
        }
        List<TestSectionContentVO> sectionContentVOS = entityContentVO.getTestSectionVOList();
        //片段为空，直接返回
        if(CollectionUtils.isEmpty(sectionContentVOS)){
            return entityContentVO;
        }
        List<String> sectionKeys = sectionContentVOS.stream().map(TestSectionContentVO::getKey).collect(Collectors.toList());

        Map<String, CaseData> keyCaseDataMap = caseDataList.stream()
                .filter(caseData -> StringUtils.isNotEmpty(caseData.getParamKey()))
                //.filter(caseData -> sectionKeys.contains(caseData.getParamKey()))
                .collect(Collectors.toMap(CaseData::getParamKey, caseData -> caseData));


        if(keyCaseDataMap!=null&& !keyCaseDataMap.isEmpty()){
            //填充片段启用状态
            sectionContentVOS.stream().forEach(section-> {
                CaseData caseData = keyCaseDataMap.getOrDefault(section.getKey(), null);
                if(caseData!=null&& StringUtils.isNotEmpty(caseData.getParamValue())){
                   section.setCaseStatus(caseData.getParamValue());
                }
                //填充步骤启用状态
                if(CollectionUtils.isNotEmpty(section.getChildren())){
                    section.getChildren().stream().forEach(step->{
                        CaseData caseDataStep = keyCaseDataMap.getOrDefault(step.getKey(), null);
                        if(caseDataStep!=null&& StringUtils.isNotEmpty(caseDataStep.getParamValue())){
                            step.setCaseStatus(caseDataStep.getParamValue());
                        }
                        //填充field
                        if(CollectionUtils.isNotEmpty(step.getStepFieldVOList())){
                            step.getStepFieldVOList().stream().forEach(field->{

                                CaseData caseDataField = keyCaseDataMap.getOrDefault(String.valueOf(field.getStepFieldId()), null);
                                //caseDataField数据可能为复合函数
                                if(caseDataField!=null&& StringUtils.isNotEmpty(caseDataField.getParamValue())){
                                    field.setParamValue(caseDataField.getParamValue());
                                    field.setValueType(caseDataField.getValueType());
                                    if(StringUtils.isNotEmpty(caseDataField.getValueDetail())){
                                        field.setValueDetail(JSON.parseObject(caseDataField.getValueDetail(), ValueDetailDTO.class));
                                    }
                                }
                            });
                        }
                    });
                }
            });
        }

        //flag=1 只展示启用的数据
        if(flag!=null&&flag==1){
            List<TestSectionContentVO> sectionVOList = entityContentVO.getTestSectionVOList();
            if(CollectionUtils.isEmpty(sectionVOList)){
                return entityContentVO;
            }
            List<TestSectionContentVO> sectionOns = sectionVOList.stream()
                    .filter(section -> SwitchEnum.ON.name().equals(section.getCaseStatus()))
                    .collect(Collectors.toList());
            entityContentVO.setTestSectionVOList(sectionOns);
            if(CollectionUtils.isEmpty(sectionOns)){
                return entityContentVO;
            }
            sectionOns.stream().forEach(section->{
                if(CollectionUtils.isNotEmpty(section.getChildren())){
                    List<SectionStepContentVO> childrenOns = section.getChildren().stream()
                            .filter(step -> SwitchEnum.ON.name().equals(step.getCaseStatus()))
                            .collect(Collectors.toList());
                    section.setChildren(childrenOns);
                }
            });

        }

        return entityContentVO;
    }
    public void turnStatus(EntityStatusTurnReq req){
        if(req==null){
            return;
        }
        String newStatus = req.getCurStatus().equals(SwitchEnum.ON.name()) ? SwitchEnum.OFF.name() : SwitchEnum.ON.name();

        if(req.getIsRoot()){
            //查section
            TestSection section = sectionService.getTestSectionById(req.getId());

            //查询section状态,并进行相应的更新或插入操作
            this.saveCaseData(req.getCaseId(),section.getKey(),newStatus);

            //当前状态为On，表示需要禁用片段，禁用片段需要禁用所有步骤
            //当前状态为OFF，表示需要启用片段，启用片段需要启用所有步骤
            List<TestSectionStep> steps = stepService.findAllBySectionId(section.getId(), 1);
            if(CollectionUtils.isEmpty(steps)){
                return;
            }
            steps.forEach(step -> {
                if(req.getCurStatus().equals(SwitchEnum.ON.name())){
                    CaseData caseData = caseDataService.getDataByKey(req.getCaseId(),step.getKey());
                    //查不到不处理，默认OFF,为On就更新为OFF
                    if(caseData!=null&&caseData.getParamValue().equals(SwitchEnum.ON.name())){
                        //更新状态
                        this.updateCaseData(caseData.getId(),SwitchEnum.OFF.name());
                        //todo 停用传值类步骤时，自动取消本步骤的全部参数传值；
                        autoSetCaseDataAssertONoROFF(req.getCaseId(),step,SwitchEnum.OFF.name());
                    }
                } else if (req.getCurStatus().equals(SwitchEnum.OFF.name())) {
                    this.saveCaseData(req.getCaseId(),step.getKey(),SwitchEnum.ON.name());
                    //todo 启用传值类步骤时，若其全部参数值均非空，则自动设置本步骤全部参数传值；
                    autoSetCaseDataAssertONoROFF(req.getCaseId(),step,SwitchEnum.ON.name());
                }

            });

        }else {
            //查步骤
            TestSectionStep step = stepService.getSectionStepById(req.getId());
            //如果启用步骤需要先启用片段
            if(req.getCurStatus().equals(SwitchEnum.OFF.name())){
                //先查询片段状态是否开了
                //查询片段
                TestSection section = sectionService.getTestSectionById(step.getSectionId());
                CaseData sectionCaseData = caseDataService.getDataByKey(req.getCaseId(),section.getKey());
                if(sectionCaseData==null){
                    this.insertCaseData(req.getCaseId(),section.getKey(),SwitchEnum.ON.name());
                }else{
                    if(!sectionCaseData.getParamValue().equals(SwitchEnum.ON.name())){
                        this.updateCaseData(sectionCaseData.getId(),SwitchEnum.ON.name());
                    }
                }
            }
            this.saveCaseData(req.getCaseId(),step.getKey(),newStatus);
            //todo 启用或禁用片段
            autoSetCaseDataAssertONoROFF(req.getCaseId(),step,newStatus);
        }
    }

    /**
     * 启用禁用步骤操作考虑
     * 1、启用传值类步骤时，若其全部参数值均非空，则自动设置本步骤全部参数传值；
     * 2、停用传值类步骤时，自动取消本步骤的全部参数传值；
     * 自动创建传值记录【title=当前步骤表达式，name=步骤参数名，from_type=12-传值步骤参数，from_id=步骤参数id，operator_logic_detail={"value":"传值","valueType":1}】。
     */
    public void autoSetCaseDataAssertONoROFF(Long caseId,TestSectionStep step,String newStatus){

        if(caseId==null||step==null) {
            return;
        }

        Integer assertType=step.getAssertType();

        //非传值类步骤，不做处理
        if(!assertType.equals(StepAssertTypeEnum.STEP_PASS.getCode())){
            return;
        }
        //查询step_field 的 Ids
        List<TestSectionStepField> stepField = stepFieldService.getStepField(step.getId());
        List<String> stepfieldIds=stepField.stream().map(item->String.valueOf(item.getId())).collect(Collectors.toList());

        if(CollectionUtils.isNotEmpty(stepfieldIds)){
            //1、停用传值类步骤时，自动取消本步骤的全部参数传值；
            if(SwitchEnum.OFF.name().equals(newStatus)){
                caseDataAssertService.deleteByCaseIdAndFromIds(caseId,stepfieldIds);
                return;
            }
            //2、启用传值类步骤时，若其全部参数值均非空，则自动设置本步骤全部参数传值；
            List<CaseData> casedatas = caseDataService.getDataByCaseIdAndKeys(caseId, stepfieldIds);
            if(CollectionUtils.isNotEmpty(casedatas) && casedatas.size()==stepfieldIds.size()){
                //查找一个参数为空值("")的参数
                CaseData paramValueIsNullData = casedatas.stream()
                        .filter(item -> StringUtils.isEmpty(item.getParamValue()))
                        .findFirst().orElse(null);
                if(paramValueIsNullData==null){
                    //【自动设置】本步骤全部参数传值；
                    caseDataAssertService.addPassByCaseIdAndStep(caseId,step.getId(),stepfieldIds);
                }
            }
        }


    }

    public void saveCaseData(Long caseId, String key,String newStatue) {
        CaseData caseData = caseDataService.getDataByKey(caseId,key);
        if(caseData!=null){
            this.updateCaseData(caseData.getId(),newStatue);
        }else{
            this.insertCaseData(caseId,key,newStatue);
        }
    }
    public void insertCaseData(Long caseId,String key,String insertStatue){
        CaseData caseData=new CaseData();
        caseData.setCaseId(caseId);
        caseData.setParamKey(key);
        caseData.setParamValue(insertStatue);
        //caseData.setValueType(1);
        caseData.setEnv(EnvEnum.SIT.name());
        caseDataService.save(caseData);
    }

    public void updateCaseData(Long id,String updateStatus){
        CaseData caseData=new CaseData();
        caseData.setId(id);
        caseData.setParamValue(updateStatus);
        caseDataService.update(caseData);
    }

    public void initWebCaseData(Long caseId, String key){

        //1、根据key获取模板信息
        TestEntity testEntity = testEntityService.getTestEntityByKey(key,null ,null);
        if(testEntity==null){
            return;
        }
        //2、获取模板下的section
        List<TestSection> sections = sectionService.getAllSectionByEntityIdStatus(testEntity.getId(),1);
        if(CollectionUtils.isEmpty(sections)){
            return;
        }
        sections.stream().forEach(section->{
            caseDataService.initSwitch(caseId,section.getKey(), EnvEnum.SIT.name());
        });
        List<Long> sectionIds = sections.stream().map(TestSection::getId).collect(Collectors.toList());
        //2、获取片段下的step
        List<TestSectionStep> steps = stepService.findAllBySectionIds(sectionIds, 1);
        if(CollectionUtils.isNotEmpty(steps)){
           steps.stream().forEach(step->{
               caseDataService.initSwitch(caseId,step.getKey(), EnvEnum.SIT.name());
           });
        }
    }

    public void swapCaseData(SwapParamReq swapParamReq){

        if(swapParamReq==null){
            throw new HTestAutoException("选择参数和目标参数不能为空");
        }
        if(StringUtils.isEmpty(swapParamReq.getOriginParamKey())||StringUtils.isEmpty(swapParamReq.getTargetParamKey())){
            throw new HTestAutoException("选择参数和目标参数不能为空");
        }
        if(swapParamReq.getOriginParamKey().equals(swapParamReq.getTargetParamKey())){
            throw new HTestAutoException("选择参数和目标参数不得相同");
        }

        //1、查询源参数所在用例的参数值
        List<CaseData> originCaseDatas = caseDataService.getAllByStepFieldId(swapParamReq.getOriginParamKey());

        Map<Long, CaseData> originCaseIdDataMap = CollectionUtils.isEmpty(originCaseDatas) ? null:
                originCaseDatas.stream()
                .collect(Collectors.toMap(CaseData::getCaseId, Function.identity(), (k1, k2) -> k1));

        //2、查询目标参数所在用例的参数值
        List<CaseData> targetCaseDatas = caseDataService.getAllByStepFieldId(swapParamReq.getTargetParamKey());

        Map<Long, CaseData> targetCaseIdDataMap = CollectionUtils.isEmpty(targetCaseDatas) ? null:
                targetCaseDatas.stream()
                .collect(Collectors.toMap(CaseData::getCaseId, Function.identity(), (k1, k2) -> k1));

        //3、查询所有的包含原参数或目标参数的用例数据
        List<CaseData> allCaseDatas = caseDataService.getCaseDataByStepFieldIds(ImmutableList.of(swapParamReq.getOriginParamKey(), swapParamReq.getTargetParamKey()));
        if(CollectionUtils.isEmpty(allCaseDatas)){
            return;
        }
        Set<Long> caseIds=allCaseDatas.stream().map(CaseData::getCaseId).collect(Collectors.toSet());
        for (Long caseId : caseIds) {
            CaseData originCaseData=null;
            CaseData targetCaseData=null;
            if(originCaseIdDataMap!=null && !originCaseIdDataMap.isEmpty()){
                originCaseData = originCaseIdDataMap.getOrDefault(caseId, null);
            }
            if(targetCaseIdDataMap!=null && !targetCaseIdDataMap.isEmpty()){
                targetCaseData = targetCaseIdDataMap.getOrDefault(caseId,null);
            }
            swapCaseData(originCaseData,targetCaseData,swapParamReq);
        }

    }

    public void swapCaseData(CaseData originData,CaseData targetData,SwapParamReq req){

        //都为null，则不需要交换，直接返回
        if(originData==null && targetData==null){
            return;
        }

        //1、暂存源参数
        CaseData tempData=originData;

        //2、设置第一个参数值
        if(targetData==null){
            caseDataService.deleteDataByStepKey(originData.getParamKey(),originData.getCaseId());
        }else {
            if(originData==null){
                CaseData caseData=new CaseData();
                //新增选择的参数
                BeanUtils.copyProperties(targetData,caseData);
                caseData.setId(null);
                caseData.setParamKey(req.getOriginParamKey());
                caseDataService.save(caseData);
            }else {
                //替换为目标值
                originData.setParamValue(targetData.getParamValue());
                originData.setValueType(targetData.getValueType());
                originData.setValueDetail(targetData.getValueDetail());
                originData.setSource(targetData.getSource());
                caseDataService.update(originData);
            }

        }

        //2、设置第二个参数值
        if(tempData==null){
            caseDataService.deleteDataByStepKey(targetData.getParamKey(),targetData.getCaseId());
        }else {
            if(targetData==null){
                CaseData caseData=new CaseData();
                //新增目标的参数
                BeanUtils.copyProperties(tempData,caseData);
                caseData.setId(null);
                caseData.setParamKey(req.getTargetParamKey());
                caseDataService.save(caseData);
            }else {
                //替换为选择值
                targetData.setParamValue(tempData.getParamValue());
                targetData.setValueType(tempData.getValueType());
                targetData.setValueDetail(tempData.getValueDetail());
                targetData.setSource(tempData.getSource());
                caseDataService.update(targetData);
            }

        }
    }

    public void batchTurnStatus(List<EntityStatusTurnReq> req) {
        for (EntityStatusTurnReq entityStatusTurnReq : req) {
            turnStatus(entityStatusTurnReq);
        }
    }
}
