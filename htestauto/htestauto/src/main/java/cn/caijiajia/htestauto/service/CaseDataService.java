package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.*;
import cn.caijiajia.htestauto.common.resp.CaseInfoResp;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.CaseDataBasicVo;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.api.ApiInfo;
import cn.caijiajia.htestauto.dto.api.NestedParameter;
import cn.caijiajia.htestauto.dto.api.Parameter;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.api.def.ApiRequest;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.enums.OperateTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseDataMapper;
import cn.caijiajia.htestauto.utils.*;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/5
 */
@Service
@Slf4j
public class CaseDataService {

    @Resource
    private CaseDataMapper caseDataMapper;

    @Resource
    private EntryInfoParamService entryInfoParamService;

    @Resource
    private StepFieldService stepFieldService;

    @Resource
    private TestSectionStepService stepService;

    @Resource
    private CaseDataAssertService caseDataAssertService;

    private static final String NULL_SYMBOL = "[NULL]";

    public void update(CaseData caseData) {
        caseData.setUpdatedBy(ParameterThreadLocal.getName());
        //caseData.setCreatedAt(null);
        caseData.setUpdatedAt(null);
        caseDataMapper.updateByPrimaryKey(caseData);
    }

    /**
     * 根据用例ID和来源查询
     */
    public List<CaseData> getByCaseIdAndSource(Long caseId, String env, CaseDataSourceEnum sourceEnum) {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId, caseId);
        condition.and().andEqual(CaseData::getEnv, env);
        condition.and().andEqual(CaseData::getSource, sourceEnum.getCode());
        List<CaseData> result = caseDataMapper.findAllByCondition(condition);
        return CollectionUtils.isEmpty(result) ? Collections.emptyList() : result;
    }

    public List<CaseData> getByParamKeyAndEnv(String paramKey, String env) {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getParamKey, paramKey);
        if (StringUtils.isNotEmpty(env)) {
            condition.and().andEqual(CaseData::getEnv, env);
        }
        return caseDataMapper.findAllByCondition(condition);
    }

    /**
     * 根据用例ID和环境，查询指定参数的值
     *
     * @param caseId   用例ID
     * @param env      环境
     * @param paramKey 参数key
     */
    public CaseData getByCaseIdAndKey(Long caseId, String env, String paramKey, String parentKey, Long paramSeq) {
        return caseDataMapper.findOne(getCommonCondition(caseId, env, paramKey, parentKey, paramSeq));
    }

    public CaseData getByCaseIdAndKey(Long caseId, String env, String paramKey) {
        return caseDataMapper.findOne(getCommonCondition(caseId, env, paramKey, null, null));
    }
    public void deleteByCondition(Long caseId, String env, String paramKey, String parentKey, Long paramSeq) {
        caseDataMapper.delete(getCommonCondition(caseId, env, paramKey, parentKey, paramSeq));
    }
    private Condition<CaseData> getCommonCondition(Long caseId, String env, String paramKey, String parentKey, Long paramSeq) {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId, caseId);
        condition.and().andEqual(CaseData::getEnv, env);
        condition.and().andEqual(CaseData::getParamKey, paramKey);
        if (parentKey != null) {
            condition.and().andEqual(CaseData::getParentKey, parentKey);
        }
        if (paramSeq != null) {
            condition.and().andEqual(CaseData::getParamSeq, paramSeq);
        }
        return condition;
    }

    /**
     * 初始化sit环境的接口数据, param_value初始化为默认值，只保存请求的参数，不保存resp参数
     * 当默认值为null，则不保存该条数据
     */
    public void initApiData(Long caseId, String env, String apiId, String apiVersion, ApiInfo apiInfo) {
        if (StringUtils.isEmpty(apiId) || StringUtils.isEmpty(apiVersion) || Objects.isNull(apiInfo)) {
            return;
        }
        //获取当前时间戳
        Calendar calendar = Calendar.getInstance();
        long timestamp = calendar.getTimeInMillis();
        this.saveDefaultApiData(caseId, env, apiInfo.getCookies(), null, null, false);
        this.saveDefaultApiData(caseId, env, apiInfo.getHeaders(), null, null, false);
        this.saveDefaultApiData(caseId, env, apiInfo.getPaths(), null, null, false);
        this.saveDefaultApiData(caseId, env, apiInfo.getQuery(), null, null, false);
        //保存reqBody
        if (apiInfo.getReqBody() != null && apiInfo.getReqBody().getSchema() != null) {
            this.saveDefaultReqBodyParam(caseId, env, apiInfo.getReqBody().getSchema().getParameters(), timestamp,
                    apiInfo.getReqBody().getSchema().getKey(), false);
        }
    }

    public void initApiDataV2(Long caseId, String env, String apiId, String apiVersion, ApiDefinition apiDefinition) {
        if (StringUtils.isEmpty(apiId) || StringUtils.isEmpty(apiVersion) || Objects.isNull(apiDefinition)) {
            return;
        }
        //获取当前时间戳
        Calendar calendar = Calendar.getInstance();
        long timestamp = calendar.getTimeInMillis();
        ApiRequest apiRequest = apiDefinition.getRequest();
        List<CaseDataVO> children = apiRequest.getChildren();
        List<CaseDataVO> cookieDataList = children.stream().filter(caseDataVO -> "cookie".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(cookieDataList)) {
            this.saveDefaultApiDataV2(caseId, env, cookieDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> headDataList = children.stream().filter(caseDataVO -> "header".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(headDataList)) {
            this.saveDefaultApiDataV2(caseId, env, headDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> pathDataList = children.stream().filter(caseDataVO -> "path".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(pathDataList)) {
            this.saveDefaultApiDataV2(caseId, env, pathDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> queryDataList = children.stream().filter(caseDataVO -> "query".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(queryDataList)) {
            this.saveDefaultApiDataV2(caseId, env, queryDataList.get(0).getChildren(), null, null, false);
        }
        List<CaseDataVO> bodyDataList = children.stream().filter(caseDataVO -> "body".equals(caseDataVO.getName())).collect(Collectors.toList());
        //保存reqBody
        if (CollectionUtils.isNotEmpty(bodyDataList) && CollectionUtils.isNotEmpty(bodyDataList.get(0).getChildren())) {
            this.saveDefaultReqBodyParamV2(caseId, env, bodyDataList.get(0).getChildren(), timestamp,
                    null, false);
        }
    }

    /**
     * 新增数据
     */
    public Long save(CaseData caseData) {
        caseData.setCreatedBy(ParameterThreadLocal.getName());
        caseData.setUpdatedBy(ParameterThreadLocal.getName());
        caseData.setCreatedAt(null);
        caseData.setUpdatedAt(null);
        caseDataMapper.save(caseData);
        return caseData.getId();
    }

    /**
     * 根据用例ID查询
     */
    public List<CaseData> getByCaseId(Long caseId, String env) {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId, caseId);
        if (StringUtils.isNotEmpty(env)) {
            condition.and().andEqual(CaseData::getEnv, env);
        }
        return caseDataMapper.findAllByCondition(condition);
    }

    /**
     * 根据用例ID删除
     */
    public void deleteByCaseId(Long caseId, EnvEnum envEnum, CaseDataSourceEnum sourceEnum) {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId, caseId);
        if (sourceEnum != null) {
            condition.and().andEqual(CaseData::getSource, sourceEnum.getCode());
        }
        if (envEnum != null) {
            condition.and().andEqual(CaseData::getEnv, envEnum.name());
        }
        caseDataMapper.delete(condition);
    }

    private void saveDefaultApiData(Long caseId, String env, List<? extends Parameter> parameters, Long timestamp,
                                    String parentKey, Boolean isParentItems) {
        if (CollectionUtils.isEmpty(parameters)) {
            return;
        }
        parameters.forEach(parameter -> {
            if (parameter.getDefaultValue() != null || isParentItems) {
                CaseData caseData = buildDefaultApiCaseData(caseId, env, parameter, timestamp, parentKey);
                if (Boolean.FALSE.equals(isParentItems)) {
                    caseData.setParentKey(null);
                    caseData.setParamSeq(null);
                }
                caseDataMapper.save(caseData);
            }
        });
    }

    private void saveDefaultApiDataV2(Long caseId, String env, List<CaseDataVO> caseDataVOList, Long timestamp,
                                      String parentKey, Boolean isParentItems) {
        if (CollectionUtils.isEmpty(caseDataVOList)) {
            return;
        }
        caseDataVOList.forEach(caseDataVO -> {
            if (caseDataVO.getDefaultValue() != null || isParentItems) {
                CaseData caseData = buildDefaultApiCaseDataV2(caseId, env, caseDataVO, timestamp, parentKey);
                if (Boolean.FALSE.equals(isParentItems)) {
                    caseData.setParentKey(null);
                    caseData.setParamSeq(null);
                }
                caseDataMapper.save(caseData);
            }
        });
    }

    private CaseData buildDefaultApiCaseData(Long caseId, String env, Parameter parameter, Long timestamp,
                                             String parentKey) {
        return buildDefaultApiCaseData(caseId, env, parameter.getKey(), timestamp, parentKey, parameter.getDefaultValue());
    }

    private CaseData buildDefaultApiCaseDataV2(Long caseId, String env, CaseDataVO caseDataVO, Long timestamp,
                                               String parentKey) {
        String paramValue = caseDataVO.getDefaultValue() == null ? null : String.valueOf(caseDataVO.getDefaultValue());
        return buildDefaultApiCaseData(caseId, env, caseDataVO.getParamKey(), timestamp, parentKey, paramValue);
    }

    private CaseData buildDefaultApiCaseData(Long caseId, String env, String paramKey, Long timestamp,
                                             String parentKey, String paramValue) {
        return CaseData.builder()
                .caseId(caseId)
                .env(env)
                .source(CaseDataSourceEnum.API.getCode())
                .valueType(ValueTypeEnum.CONSTANT.getCode())
                .paramKey(paramKey)
                .parentKey(parentKey)
                .paramValue(paramValue)
                .paramSeq(timestamp)
                .createdBy(ParameterThreadLocal.getName())
                .updatedBy(ParameterThreadLocal.getName())
                .build();
    }

    private void saveDefaultReqBodyParam(Long caseId, String env, List<NestedParameter> parameters, Long timestamp,
                                         String parentKey, Boolean isParentItems) {
        if (CollectionUtils.isNotEmpty(parameters)) {
            for (NestedParameter parameter : parameters) {
                if (Boolean.TRUE.equals(parameter.getIsItems()) && CollectionUtils.isEmpty(parameter.getChildren())) {
                    //array中基本类型，例如：int、string。则只保存item自己的一条
                    CaseData itemData = buildDefaultApiCaseData(caseId, env, parameter, timestamp, parentKey);
                    this.save(itemData);
                } else if (Boolean.TRUE.equals(parameter.getIsItems()) && CollectionUtils.isNotEmpty(parameter.getChildren())) {
                    initArrayParam(caseId, env, parameter, timestamp, parentKey, true);
                } else {
                    saveDefaultReqBodyParam(caseId, env, parameter.getChildren(), timestamp, parameter.getKey(), parameter.getIsItems());
                }
            }
        }
        saveDefaultApiData(caseId, env, parameters, timestamp, parentKey, isParentItems);
    }

    private void saveDefaultReqBodyParamV2(Long caseId, String env, List<CaseDataVO> caseDataVOList, Long timestamp,
                                           String parentKey, Boolean isParentItems) {
        if (CollectionUtils.isNotEmpty(caseDataVOList)) {
            for (CaseDataVO caseDataVO : caseDataVOList) {
                if (Boolean.TRUE.equals(caseDataVO.getIsItems()) && CollectionUtils.isEmpty(caseDataVO.getChildren())) {
                    //array中基本类型，例如：int、string。则只保存item自己的一条
                    CaseData itemData = buildDefaultApiCaseDataV2(caseId, env, caseDataVO, timestamp, parentKey);
                    this.save(itemData);
                } else if (Boolean.TRUE.equals(caseDataVO.getIsItems()) && CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    initArrayParamV2(caseId, env, caseDataVO, timestamp, parentKey, true);
                } else {
                    saveDefaultReqBodyParamV2(caseId, env, caseDataVO.getChildren(), timestamp, caseDataVO.getParamKey(), caseDataVO.getIsItems());
                }
            }
        }
        saveDefaultApiDataV2(caseId, env, caseDataVOList, timestamp, parentKey, isParentItems);
    }

    private void initArrayParam(Long caseId, String env, NestedParameter parameter, Long timestamp,
                                String parentKey, boolean flag) {
        if (CollectionUtils.isNotEmpty(parameter.getChildren())) {
            for (NestedParameter child : parameter.getChildren()) {
                initArrayParam(caseId, env, child, timestamp, parameter.getKey(), false);
            }
        }
        String parentKey2 = flag ? parentKey : parentKey + "_" + timestamp;
        CaseData caseData = buildDefaultApiCaseData(caseId, env, parameter, timestamp, parentKey2);
        this.save(caseData);
    }

    private void initArrayParamV2(Long caseId, String env, CaseDataVO caseDataVO, Long timestamp,
                                  String parentKey, boolean flag) {
        if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
            for (CaseDataVO child : caseDataVO.getChildren()) {
                initArrayParamV2(caseId, env, child, timestamp, caseDataVO.getParamKey(), false);
            }
        }
        String parentKey2 = flag ? parentKey : parentKey + "_" + timestamp;
        CaseData caseData = buildDefaultApiCaseDataV2(caseId, env, caseDataVO, timestamp, parentKey2);
        this.save(caseData);
    }

    /**
     * 设置接口参数的值
     */
    public void setApiParamValue(SetParamValueReq req) {

        //查询一下该条记录的步骤Id,并得到所有的stepField 在caseData 中的记录
        if(StringUtils.isEmpty(req.getParamKey())||req.getCaseId()==null){
            return;
        }

        //清空该条数据
        if (req.getParamValue() == null && req.getValueDetail() == null && StringUtils.isBlank(req.getParentKey())) {
            //删除方法订正
            //caseDataMapper.deleteByCaseIdAndParam(req.getCaseId(), req.getParamKey(), req.getEnv(), req.getParentKey(), req.getParamSeq());
            this.deleteByCondition(req.getCaseId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
            //todo 编辑传值类步骤的某个参数值后，若参数为空值（“”）参数，则【自动取消】该参数传值
            autoSetCaseDataAssertSingle(req.getStepId(),req.getCaseId(),req.getParamKey());

            return;
        }
        CaseData caseData = this.getByCaseIdAndKey(req.getCaseId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
        if (caseData == null) {
            if (req.getParamValue() != null || req.getValueDetail() != null) {
                //重新设置值，需要新增一条数据
                if (req.getValueDetail() != null) {
                    //设置为复合型
                    ValueDetailDTO valueDetailDTO = req.getValueDetail();
                    CaseData caseData1 = new CaseData();
                    caseData1.setCaseId(req.getCaseId());
                    caseData1.setEnv(req.getEnv());
                    caseData1.setValueType(ValueTypeEnum.COMPLEX.getCode());
                    caseData1.setParamKey(req.getParamKey());
                    caseData1.setParamValue(req.getParamValue());
                    caseData1.setValueDetail(JSON.toJSONString(valueDetailDTO));
                    caseData1.setParentKey(req.getParentKey());
                    caseData1.setParamSeq(req.getParamSeq());
                    String entryParamType = entryInfoParamService.entryParamExist(req.getCaseId(), req.getParamKey());
                    caseData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                    if (StringUtils.isNotEmpty(entryParamType)) {
                        caseData1.setParamIn(entryParamType);
                    }
                    this.save(caseData1);
                } else {
                    //设置为常值
                    CaseData caseData1 = new CaseData();
                    caseData1.setCaseId(req.getCaseId());
                    caseData1.setEnv(req.getEnv());
                    caseData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                    caseData1.setParamKey(req.getParamKey());
                    caseData1.setParamValue(req.getParamValue());
                    caseData1.setParamSeq(req.getParamSeq());
                    caseData1.setParentKey(req.getParentKey());
                    String entryParamType = entryInfoParamService.entryParamExist(req.getCaseId(), req.getParamKey());
                    caseData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                    if (StringUtils.isNotEmpty(entryParamType)) {
                        caseData1.setParamIn(entryParamType);
                    }
                    this.save(caseData1);
                }
            }
            //todo 编辑传值类步骤的某个参数值后，若参数值非空，则【自动设置】该参数传值；
            //todo 编辑传值类步骤的某个参数值后，若参数为空值（“”），则【自动取消本】该参数传值。
            autoSetCaseDataAssertSingle(req.getStepId(),req.getCaseId(),req.getParamKey());
            return;
        }
        caseData.setEnv(req.getEnv());
        caseData.setParamValue(req.getParamValue());
        if (NULL_SYMBOL.equals(req.getParamValue())) {
            //特殊处理，参数设置为NULL
            caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
            caseData.setValueDetail("");
        }
        if (req.getValueDetail() == null) {
            //没有复合型参数值，说明为参数值为常量
            caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
            caseData.setValueDetail("");
        }
        if (req.getValueDetail() != null) {
            caseData.setValueType(ValueTypeEnum.COMPLEX.getCode());
            ValueDetailDTO valueDetailDTO = req.getValueDetail();
            caseData.setValueDetail(JSON.toJSONString(valueDetailDTO));
        }
        this.update(caseData);

        //todo 编辑传值类步骤的某个参数值后，若参数值非空，则【自动设置】本参数传值；
        //todo 编辑传值类步骤的某个参数值后，若为空值参数，则【自动取消本】参数传值。
        autoSetCaseDataAssertSingle(req.getStepId(),req.getCaseId(),req.getParamKey());
        //autoSetCaseDataAssert(req.getCaseId(),stepId);
    }
    /**
     * 自动设置该参数传值==设置单个参数传值
     *
     * 编辑操作只考虑【启用传值类型】的步骤
     * 编辑传值类步骤的某个参数值后，若所属步骤的该参数值非空，则自动设置该参数传值；
     * 编辑传值类步骤的某个参数值后，若所属步骤的该参数值为空，则自动取消该参数传值；
     */
    public void autoSetCaseDataAssertSingle(Long stepId,Long caseId,String paramKey){
        if(stepId==null){
            return;
        }

//        if(stepFieldId==null) {
//            return;
//        }
//        TestSectionStepField sectionStepField = stepFieldService.getStepFieldById(stepFieldId);
//
//        if(sectionStepField==null){
//            return;
//        }
//        Long stepId=sectionStepField.getStepId();
        TestSectionStep step = stepService.findByPrimaryKey(stepId);

        if(step==null){
            return;
        }
        Integer assertType=step.getAssertType();

        //非传值类步骤，不做处理
        if(assertType!=1){
            return;
        }

        //查询步骤启用/禁用记录
        CaseData caseDataStep = this.getDataByKey(caseId,step.getKey());

        //被停用的步骤，不做处理，启用时会统一处理
        if(caseDataStep==null||SwitchEnum.OFF.name().equals(caseDataStep.getParamValue())){
            return;
        }

        //String paramKey=String.valueOf(stepFieldId);

        //查询该参数caseData记录
        CaseData caseData = this.getDataByKey(caseId, paramKey);
        //todo 若该参数值为空，则自动取消该参数传值；
        if(caseData==null||StringUtils.isEmpty(caseData.getParamValue())){
            caseDataAssertService.deleteByCaseIdAndFromId(caseId,paramKey);
            return;
        }
        //todo 若该参数值非空，则自动设置该参数传值；
        caseDataAssertService.addPassByCaseIdAndStep(caseId,stepId,caseData);
    }

    /**
     * 自动设置本步骤全部参数传值--全部参数传值
     *
     * 编辑操作只考虑【启用传值类型】的步骤
     * 编辑传值类步骤的某个参数值后，若所属步骤的全部参数值均非空，则自动设置本步骤全部参数传值；
     * 编辑传值类步骤的某个参数值后，若所属步骤的全部参数中存在空值参数，则自动取消本步骤全部参数传值。
     */
    public void autoSetCaseDataAssert(Long caseId,Long stepId){

        if(stepId==null) {
            return;
        }

        TestSectionStep step = stepService.findByPrimaryKey(stepId);

        if(step==null){
            return;
        }
        Integer assertType=step.getAssertType();

        //非传值类步骤，不做处理
        if(assertType!=1){
            return;
        }
        Condition<CaseData> condition=new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId,caseId);
        condition.and().andEqual(CaseData::getParamKey,step.getKey());
        CaseData caseData = caseDataMapper.findOne(condition);

        //被停用的步骤，不做处理
        if(caseData==null||SwitchEnum.OFF.name().equals(caseData.getParamValue())){
            return;
        }

        //查询stepFieldIds
        List<TestSectionStepField> stepField = stepFieldService.getStepField(stepId);
        List<String> stepFieldIds=stepField.stream().map(item->String.valueOf(item.getId())).collect(Collectors.toList());

        if(CollectionUtils.isNotEmpty(stepFieldIds)){
            List<CaseData> casedatas = getDataByCaseIdAndKeys(caseId, stepFieldIds);
            //若dataByCaseIdAndKeys列表数量<fieldIds ，则说明存在空值参数（null）
            if(CollectionUtils.isEmpty(casedatas)||casedatas.size()<stepFieldIds.size()){
                //自动取消本步骤的全部参数传值
                caseDataAssertService.deleteByCaseIdAndFromIds(caseId,stepFieldIds);
                return;
            }
            //查找一个参数为空值("")的参数
            CaseData paramValueIsNullData = casedatas.stream()
                    .filter(item -> StringUtils.isEmpty(item.getParamValue()))
                    .findFirst().orElse(null);
            if(paramValueIsNullData!=null){
                //若所属步骤的全部参数中存在空值参数，则自动取消本步骤全部参数传值
                caseDataAssertService.deleteByCaseIdAndFromIds(caseId,stepFieldIds);
                return;
            }
            //【自动设置】本步骤全部参数传值；
            caseDataAssertService.addPassByCaseIdAndStep(caseId,stepId,stepFieldIds);

        }
    }
    /**
     * 批量设置参数值
     */
    public void setApiParamValueV2(SetParamValueV2Req req) {
        if (CollectionUtils.isEmpty(req.getParam())) {
            return;
        }
        if (ValueTypeEnum.CONSTANT.getCode().equals(req.getValueType())) {
            if (req.getParamValue() == null) {
                //清除数据
                req.getParam().forEach(param -> {
                    CaseData targetData = this.getByCaseIdAndKey(req.getCaseId(), req.getEnv(), param.getParamKey(), param.getParentKey(), param.getParamSeq());
                    if (StringUtils.isBlank(param.getParentKey())) {
                        if(targetData!=null){
                            caseDataMapper.deleteByPrimaryKey(targetData.getId());
                        }
                    } else {
                        //说明数组中的，保留该条记录，清除paramValue
                        caseDataMapper.updateParamValueNull(targetData.getId());
                    }
                    //todo 编辑传值类步骤的某个参数值后，若参数值非空，则【自动设置】该参数传值；
                    //todo 编辑传值类步骤的某个参数值后，若参数为空值（“”），则【自动取消本】该参数传值。
                    this.autoSetCaseDataAssertSingle(req.getStepId(),req.getCaseId(),param.getParamKey());
                });
            } else {
                req.getParam().forEach(param -> {
                    CaseData caseData = this.getByCaseIdAndKey(req.getCaseId(), req.getEnv(), param.getParamKey(), param.getParentKey(), param.getParamSeq());
                    if (caseData == null) {
                        if (req.getParamValue() != null) {
                            //重新设置值，需要新增一条数据。设置为常值
                            CaseData caseData1 = new CaseData();
                            caseData1.setCaseId(req.getCaseId());
                            caseData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                            caseData1.setParamKey(param.getParamKey());
                            caseData1.setEnv(req.getEnv());
                            caseData1.setParamValue(req.getParamValue());
                            caseData1.setParentKey(param.getParentKey());
                            caseData1.setParamSeq(param.getParamSeq());
                            String entryParamType = entryInfoParamService.entryParamExist(req.getCaseId(), param.getParamKey());
                            caseData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                            if (StringUtils.isNotEmpty(entryParamType)) {
                                caseData1.setParamIn(entryParamType);
                            }
                            this.save(caseData1);
                        }
                    } else {
                        //更新参数值为常量
                        caseData.setParamValue(req.getParamValue());
                        caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                        caseData.setValueDetail("");
                        caseData.setParamSeq(param.getParamSeq());
                        caseData.setParentKey(param.getParentKey());
                        this.update(caseData);
                    }
                    //todo 编辑传值类步骤的某个参数值后，若参数值非空，则【自动设置】该参数传值；
                    //todo 编辑传值类步骤的某个参数值后，若参数为空值（“”），则【自动取消本】该参数传值。
                    this.autoSetCaseDataAssertSingle(req.getStepId(),req.getCaseId(),param.getParamKey());
                });
            }
        }
    }

    /**
     * 恢复参数值为默认值
     */
    public void recoverParamDefaultValue(SetParamDefaultReq req) {
        CaseData caseData = this.getByCaseIdAndKey(req.getCaseId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
        Object defaultValue = req.getDefaultValue();
        if (defaultValue == null && StringUtils.isBlank(req.getParentKey())) {
            //删除该条数据
            this.deleteByCaseIdAndParam(req.getCaseId(), req.getEnv(), req.getParamKey(), req.getParentKey(), req.getParamSeq());
            List<SetParamDefaultReq> children = req.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                for (SetParamDefaultReq child : children) {
                    recoverParamDefaultValue(child);
                }
            }
        } else if (defaultValue == null && StringUtils.isNotBlank(req.getParentKey())) {
            //说明为数组中的，清除paramValue字段
            caseDataMapper.updateParamValueNull(caseData.getId());
            if (CollectionUtils.isNotEmpty(req.getChildren())) {
                for (SetParamDefaultReq child : req.getChildren()) {
                    recoverParamDefaultValue(child);
                }
            }
        } else {
            if (caseData == null) {
                //新增一条记录
                CaseData caseData1 = new CaseData();
                caseData1.setCaseId(req.getCaseId());
                caseData1.setParamKey(req.getParamKey());
                caseData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                caseData1.setParamValue(String.valueOf(defaultValue));
                caseData1.setEnv(req.getEnv());
                caseData1.setParentKey(req.getParentKey());
                caseData1.setParamSeq(req.getParamSeq());
                this.save(caseData1);
            } else {
                //更新
                caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                caseData.setParamValue(String.valueOf(defaultValue));
                caseData.setValueDetail("");
                this.update(caseData);
            }
            List<SetParamDefaultReq> children = req.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                for (SetParamDefaultReq child : children) {
                    recoverParamDefaultValue(child);
                }
            }
        }
    }

    /**
     * 删除来源于请求入口中的参数
     *
     * @param caseId     用例ID
     * @param env        环境
     * @param sourceEnum 来源
     */
    public void deleteByCaseIdAndType(Long caseId, String env, CaseDataSourceEnum sourceEnum) {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId, caseId);
        condition.and().andEqual(CaseData::getEnv, env);
        condition.and().andEqual(CaseData::getSource, sourceEnum.getCode());
        caseDataMapper.delete(condition);
    }

    /**
     * 公共查询
     *
     * @param req 查询内容
     * @return condition
     */
    public Condition<CaseData> commonCondition(SetItemsValueReq req) {
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId, req.getCaseId());
        condition.and().andEqual(CaseData::getEnv, req.getEnv());
        condition.and().andEqual(CaseData::getParamKey, req.getParamKey());
        return condition;
    }

    private void deleteByCaseIdAndParam(Long caseId, String env, String paramKey, String parentKey, Long paramSeq) {
        caseDataMapper.delete(getCommonCondition(caseId, env, paramKey, parentKey, paramSeq));
    }

    /**
     * 删除来源于请求入口中的参数
     *
     * @param req 入参
     */
    public void setItemsValue(SetItemsReq req) {
        if (Objects.isNull(req) || CollectionUtils.isEmpty(req.getSetItemsValueReqs())) {
            throw new HTestAutoException("item参数不能为空");
        }
        //新增item
        if (OperateTypeEnum.ADD.getCode().equals(req.getOperateType())) {
            req.getSetItemsValueReqs().forEach(item -> {
                CaseData caseData = new CaseData();
                BeanUtils.copyProperties(item, caseData);
                caseData.setCreatedBy(ParameterThreadLocal.getName());
                caseData.setUpdatedBy(ParameterThreadLocal.getName());
                caseDataMapper.save(caseData);
            });
        } else if (OperateTypeEnum.DELETE.getCode().equals(req.getOperateType())) {
            SetItemsValueReq itemsValueReq = req.getSetItemsValueReqs().get(0);
            Condition<CaseData> findcondition = commonCondition(itemsValueReq);
            long count = caseDataMapper.countByCondition(findcondition);
            if (count == 1) {
                throw new HTestAutoException("删除失败, 至少保留一个Items节点");
            }
            req.getSetItemsValueReqs().forEach(item -> {
                Condition<CaseData> condition = commonCondition(item);
                condition.and().andEqual(CaseData::getParamSeq, item.getParamSeq());
                caseDataMapper.delete(condition);
            });
        }
    }

    public void deleteByCaseIdsAndParamKey(List<Long> caseIds,String paramKey) {
        if (CollectionUtils.isEmpty(caseIds)||StringUtils.isEmpty(paramKey)) {
            return;
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andIn(CaseData::getCaseId, caseIds);
        condition.and().andEqual(CaseData::getParamKey, paramKey);
        caseDataMapper.delete(condition);
    }
    public void deleteByCaseIdAndParamKey(Long caseId,String paramKey) {
        if (caseId==null || StringUtils.isEmpty(paramKey)) {
            return;
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId, caseId);
        condition.and().andEqual(CaseData::getParamKey, paramKey);
        caseDataMapper.delete(condition);
    }
    public void deleteByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andIn(CaseData::getCaseId, caseIds);
        caseDataMapper.delete(condition);
    }

    @Transactional(rollbackFor = Exception.class)
    public void importData(ImportDataReq req) {
        // 1、解析json，获取jsonArray大小，组装成map
//        Map<String, Integer> jsonArraySizeToMap = JsonArrayParserUtils.parseJsonArraySizeToMap(req.getJsonValue());
//
//        // 2、对CaseData做处理，将每个array下节点转成平行结构
//        Map<String, CaseDataBasicVo> caseDataItemsMap = CaseDataItemParseUtils.buildCaseDataItems(req.getStart(), req.getCaseData());
//
//        // 3、以jsonArraySizeToMap为基准，将caseDataItemsMapList中的数据进行匹配。匹配到，进行ITEMS新增操作
//        matchAndAddItems(jsonArraySizeToMap, caseDataItemsMap);

        // 4、处理Json数据，生成扁平结构数据
        Map<String, Object> jsonToMap = JsonParserUtils.parseJsonToMap(req.getJsonValue());

        // 5、处理请求参数数据，需要获取最新的CaseData数据
        List<CaseDataBasicVo> caseDataList = CaseDataParseUtils.parseCaseDataToArray(req.getStart(), req.getCaseData());


        // 3、两边进行匹配
        if (CollectionUtils.isNotEmpty(caseDataList)) {
            for (CaseDataBasicVo caseData : caseDataList) {
                Object jsonObj = jsonToMap.get(caseData.getName());
                if (Objects.nonNull(jsonObj)) {
                    CaseData findData = caseDataMapper.findOne(getCommonCondition(req.getCaseId(), req.getEnv(), caseData.getParamKey(), caseData.getParentKey(), caseData.getParamSeq()));
                    if (Objects.nonNull(findData)) {
                        findData.setParamValue(String.valueOf(jsonObj));
                        findData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                        findData.setValueDetail(null);
                        findData.setUpdatedBy(ParameterThreadLocal.getName());
                        caseDataMapper.updateByPrimaryKey(findData);
                    } else {
                        CaseData newData = new CaseData();
                        BeanUtils.copyProperties(caseData, newData);
                        newData.setParamValue(String.valueOf(jsonObj));
                        newData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                        newData.setCreatedBy(ParameterThreadLocal.getName());
                        newData.setUpdatedBy(ParameterThreadLocal.getName());
                        caseDataMapper.save(newData);
                    }
                }
            }
        }
    }

    private void matchAndAddItems(Map<String, Integer> jsonArraySizeToMap, Map<String, CaseDataBasicVo> caseDataItemsMapList) {

        if (jsonArraySizeToMap != null && caseDataItemsMapList != null) {
            jsonArraySizeToMap.forEach((key, value) -> {
                if (value > 0) {
                    CaseDataBasicVo caseDataBasicVoList = caseDataItemsMapList.get(key);
                    CaseDataItemParseUtils.buildAddItems(caseDataBasicVoList);
                }
            });
        }

    }


    //判断是否删除，首先判断开关是否开启,会被很多用例用到
    public String getStepOrSectionSwitch(String key) {
        if(StringUtils.isEmpty(key)){
            return SwitchEnum.OFF.name();
        }
        //判断启用禁用，查找启用数据
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getParamKey, key);
        condition.and().andEqual(CaseData::getParamValue, SwitchEnum.ON.name());
        CaseData caseData = caseDataMapper.findOne(condition);

        //有启用数据，则返回On
        if(caseData!=null){
            return SwitchEnum.ON.name();
        }
        //在任何一个用例中开启都是On
        /*if(caseDatas.stream().anyMatch(caseData -> caseData.getParamValue().equals(SwitchEnum.ON.name()))){
            return SwitchEnum.ON.name();
        }*/

        return SwitchEnum.OFF.name();


    }



    public CaseData getDataByKey(Long caseId,String key){
        //判断启用禁用
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getParamKey, key);
        condition.and().andEqual(CaseData::getCaseId, caseId);
        return caseDataMapper.findOne(condition);
    }

    public List<CaseData> getDataByCaseIdAndKeys(Long caseId,List<String> keys){
        if(CollectionUtils.isEmpty(keys)|| caseId==null){
            return Collections.emptyList();
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getCaseId,caseId);
        condition.and().andIn(CaseData::getParamKey, keys);
        return  caseDataMapper.findAllByCondition(condition);
    }

    public void deleteDataByStepKey(String stepKey,Long caseId) {
        if(StringUtils.isEmpty(stepKey)){
            return ;
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getParamKey, stepKey);

        if(caseId!=null){
            condition.and().andEqual(CaseData::getCaseId,caseId);
        }
        caseDataMapper.delete(condition);
    }

    public void deleteDataByStepFieldIds(List<String> stepFieldIds) {
        if(CollectionUtils.isEmpty(stepFieldIds)){
            return ;
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andIn(CaseData::getParamKey, stepFieldIds);
        caseDataMapper.delete(condition);
    }

    public CaseData getCaseDataByStepFieldId(String stepFieldId){
        if(StringUtils.isEmpty(stepFieldId)){
            return null ;
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getParamKey, stepFieldId);
        return caseDataMapper.findOne(condition);
    }

    public List<CaseData> getAllByStepFieldId(String stepFieldId){
        if(StringUtils.isEmpty(stepFieldId)){
            return Collections.emptyList();
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andEqual(CaseData::getParamKey, stepFieldId);
        return caseDataMapper.findAllByCondition(condition);
    }
    public List<CaseData> getCaseDataByStepFieldIds(List<String> stepFieldIds){
        if(CollectionUtils.isEmpty(stepFieldIds)){
            return Collections.emptyList() ;
        }
        Condition<CaseData> condition = new Condition<>(CaseData.class);
        condition.and().andIn(CaseData::getParamKey, stepFieldIds);
        return caseDataMapper.findAllByCondition(condition);
    }
    public void initSwitch(Long caseId,String key,String env){
        CaseData caseData=new CaseData();
        caseData.setCaseId(caseId);
        caseData.setParamKey(key);
        caseData.setParamValue(SwitchEnum.ON.name());
        caseData.setEnv(env);
        caseDataMapper.save(caseData);
    }

    @Resource
    private CaseInfoService caseInfoService;
    public List<CaseInfoResp> obtainRelatedCase(BatchQueryCaseDataReq req) {
        if(req.getCaseId()==null||StringUtils.isEmpty(req.getParamKey())){
            throw new HTestAutoException("用例Id和用例paramKey不能为空！");
        }
        String paramKey = req.getParamKey();
        //1、从caseData表查询记录，查找已存在的
        List<CaseData> caseDatas = this.getByParamKeyAndEnv(paramKey, null);

        //2、构造map
        Map<Long, CaseData> caseIdAndDataMap = CollectionUtils.isEmpty(caseDatas)? null:
                 caseDatas.stream()
                .filter(caseD -> caseD.getCaseId()!=null)
                .collect(Collectors.toMap(CaseData::getCaseId, Function.identity(), (k1, k2) -> k2));
                //.forEach(caseD->caseIdAndValueMap.put(caseD.getCaseId(), caseD.getParamValue()));

        //3、查询当前用户的用例列表
        CaseInfoDO curCase = caseInfoService.getById(req.getCaseId());
        //根据entity查询：为了获取引用该模板（接口）的所有用例，包括引用了但没赋值的用例
        //PageHelper.startPage(req.getPageNum(), req.getPageSize());
        if(StringUtils.isEmpty(req.getOwner())){
            req.setOwner(ParameterThreadLocal.getName());
        }
        List<CaseInfoDO> caseInfoDOS = caseInfoService.getCaseInfosByEntity(curCase.getEntityId(),null,req.getOwner());

        //4、构造resp，实际没有分页前端分页
        return JavaBeanUtils.copyBeans(caseInfoDOS, CaseInfoResp.class,(caseInfo,resp)->{
            resp.setId(caseInfo.getId());
            resp.setParamKey(req.getParamKey());
            if(caseIdAndDataMap!=null&&!caseIdAndDataMap.isEmpty()){
                CaseData caseData = caseIdAndDataMap.getOrDefault(caseInfo.getId(), null);
                if(caseData!=null){
                    resp.setParamValue(caseData.getParamValue());
                    resp.setValueType(caseData.getValueType());
                    resp.setValueDetail(caseData.getValueDetail());
                    resp.setEnv(caseData.getEnv());
                    resp.setSource(caseData.getSource());
                    resp.setParamIn(caseData.getParamIn());
                }
            }
        });

    }

    @Transactional(rollbackFor = Exception.class)
    public void batchEditCaseData(List<CaseInfoResp> req){
        if(CollectionUtils.isEmpty(req)){
            return;
        }
        for (CaseInfoResp info : req) {
            CaseData caseData = this.getByCaseIdAndKey(info.getId(), info.getEnv(), info.getParamKey());
            if (caseData == null) {
                if (info.getParamValue()==null && StringUtils.isEmpty(info.getValueDetail())) {
                    continue;
                }
                //重新设置值，需要新增一条数据
                if (StringUtils.isNotEmpty(info.getValueDetail())|| ValueTypeEnum.COMPLEX.getCode().equals(info.getValueType())) {
                    //设置为复合型
                    //ValueDetailDTO valueDetailDTO = copyData.getValueDetail();
                    CaseData caseData1 = new CaseData();
                    caseData1.setCaseId(info.getId());
                    caseData1.setEnv(info.getEnv());
                    caseData1.setValueType(ValueTypeEnum.COMPLEX.getCode());
                    caseData1.setParamKey(info.getParamKey());
                    caseData1.setParamValue(info.getParamValue());
                    //caseData1.setValueDetail(JSON.toJSONString(valueDetailDTO));
                    caseData1.setValueDetail(info.getValueDetail());
                    //caseData1.setParentKey(info.getParentKey());
                    //caseData1.setParamSeq(info.getParamSeq());
                    String entryParamType = entryInfoParamService.entryParamExist(info.getId(), info.getParamKey());
                    caseData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                    if (StringUtils.isNotEmpty(entryParamType)) {
                        caseData1.setParamIn(entryParamType);
                    }
                    this.save(caseData1);
                } else {
                    //设置为常值
                    CaseData caseData1 = new CaseData();
                    caseData1.setCaseId(info.getId());
                    caseData1.setEnv(info.getEnv());
                    caseData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                    caseData1.setParamKey(info.getParamKey());
                    caseData1.setParamValue(info.getParamValue());
                    //caseData1.setParamSeq(req.getParamSeq());
                    //caseData1.setParentKey(req.getParentKey());
                    String entryParamType = entryInfoParamService.entryParamExist(info.getId(), info.getParamKey());
                    caseData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                    if (StringUtils.isNotEmpty(entryParamType)) {
                        caseData1.setParamIn(entryParamType);
                    }
                    this.save(caseData1);
                }

            }else {
                if(info.getParamValue()==null && StringUtils.isEmpty(info.getValueDetail())){
                    this.deleteByCaseIdAndParamKey(info.getId(),info.getParamKey());
                    continue;
                }
                caseData.setEnv(info.getEnv());
                caseData.setParamValue(info.getParamValue());
                if (NULL_SYMBOL.equals(info.getParamValue())) {
                    //特殊处理，参数设置为NULL
                    caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                    caseData.setValueDetail("");
                }
                if (StringUtils.isEmpty(info.getValueDetail())) {
                    //没有复合型参数值，说明为参数值为常量
                    caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                    caseData.setValueDetail("");
                }else {
                    caseData.setValueType(ValueTypeEnum.COMPLEX.getCode());
                    caseData.setValueDetail(info.getValueDetail());
                }
                this.update(caseData);
            }

        }
    }
    /**
     * 全量粘贴
     * @param req
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchPasteCaseData(BatchEditCaseDataReq req){
        //全量的列表分页了，还能返回所有的caseIds？
        if(Boolean.FALSE.equals(req.getAll()) && CollectionUtils.isEmpty(req.getCaseIds())){
            throw new HTestAutoException("请选择用例！");
        }
        if(req.getCaseInfoResp()==null){
            throw new HTestAutoException("未提供要修改后的参数值！");
        }

        CaseInfoResp copyData = req.getCaseInfoResp();

        if(StringUtils.isEmpty(copyData.getParamKey())){
            throw new HTestAutoException("未提供要修改参数key！");
        }

        List<Long> caseIds= Boolean.TRUE.equals(req.getAll()) ? this.getBatchEditDataCaseIds(copyData.getId(),req.getOwner())
                                                                : req.getCaseIds();
        //全量粘贴值
        if(CollectionUtils.isEmpty(caseIds)){
            return;
        }
        for (Long caseId : caseIds) {
            CaseData caseData = this.getByCaseIdAndKey(caseId, req.getEnv(), copyData.getParamKey());
            if (caseData == null) {
                if (StringUtils.isNotEmpty(copyData.getParamValue()) || StringUtils.isNotEmpty(copyData.getValueDetail())) {
                    //重新设置值，需要新增一条数据
                    if (StringUtils.isNotEmpty(copyData.getValueDetail())) {
                        //设置为复合型
                        //ValueDetailDTO valueDetailDTO = copyData.getValueDetail();
                        CaseData caseData1 = new CaseData();
                        caseData1.setCaseId(caseId);
                        caseData1.setEnv(req.getEnv());
                        caseData1.setValueType(ValueTypeEnum.COMPLEX.getCode());
                        caseData1.setParamKey(copyData.getParamKey());
                        caseData1.setParamValue(copyData.getParamValue());
                        //caseData1.setValueDetail(JSON.toJSONString(valueDetailDTO));
                        caseData1.setValueDetail(copyData.getValueDetail());
                        //caseData1.setParentKey(caseData.getParentKey());
                        //caseData1.setParamSeq(copyData.getParamSeq());
                        String entryParamType = entryInfoParamService.entryParamExist(caseId, copyData.getParamKey());
                        caseData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                        if (StringUtils.isNotEmpty(entryParamType)) {
                            caseData1.setParamIn(entryParamType);
                        }
                        this.save(caseData1);
                    } else {
                        //设置为常值
                        CaseData caseData1 = new CaseData();
                        caseData1.setCaseId(caseId);
                        caseData1.setEnv(req.getEnv());
                        caseData1.setValueType(ValueTypeEnum.CONSTANT.getCode());
                        caseData1.setParamKey(copyData.getParamKey());
                        caseData1.setParamValue(copyData.getParamValue());
                        //caseData1.setParamSeq(req.getParamSeq());
                        //caseData1.setParentKey(req.getParentKey());
                        String entryParamType = entryInfoParamService.entryParamExist(caseId, copyData.getParamKey());
                        caseData1.setSource(StringUtils.isEmpty(entryParamType) ? CaseDataSourceEnum.API.getCode() : CaseDataSourceEnum.ENTRY.getCode());
                        if (StringUtils.isNotEmpty(entryParamType)) {
                            caseData1.setParamIn(entryParamType);
                        }
                        this.save(caseData1);
                    }
                }
                continue;
            }
            caseData.setEnv(req.getEnv());
            caseData.setParamValue(copyData.getParamValue());
            if (NULL_SYMBOL.equals(copyData.getParamValue())) {
                //特殊处理，参数设置为NULL
                caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                caseData.setValueDetail("");
            }
            if (StringUtils.isEmpty(copyData.getValueDetail())) {
                //没有复合型参数值，说明为参数值为常量
                caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
                caseData.setValueDetail("");
            }else {
                caseData.setValueType(ValueTypeEnum.COMPLEX.getCode());
                caseData.setValueDetail(copyData.getValueDetail());
            }
            this.update(caseData);
        }
    }

    public List<Long> getBatchEditDataCaseIds(Long caseId,String owner){

        if(caseId==null){
            throw new HTestAutoException("全量粘贴（全量删除）：要复制（清空）的的用例Id不能为空！");
        }
        //1、查询当前用户的用例列表
        CaseInfoDO curCase = caseInfoService.getById(caseId);
        List<CaseInfoDO> caseInfoDOS = caseInfoService.getCaseInfosByEntity(curCase.getEntityId(),null,owner);

        if(CollectionUtils.isEmpty(caseInfoDOS)){
            return null;
        }
        return caseInfoDOS.stream().map(CaseInfoDO::getId).collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchClearCaseData(BatchEditCaseDataReq req){

        //
        if(Boolean.FALSE.equals(req.getAll()) && CollectionUtils.isEmpty(req.getCaseIds())){
            throw new HTestAutoException("请选择用例！");
        }

        if(req.getCaseInfoResp()==null){
            throw new HTestAutoException("未提供要清除的参数key");
        }

        //不能根据ParamKey直接清除参数，为了避免其他接口的ParamKey重复，误删
        CaseInfoResp clearData = req.getCaseInfoResp();

        if(StringUtils.isEmpty(clearData.getParamKey())){
            throw new HTestAutoException("未提供要清除的参数key！");
        }

        List<Long> caseIds= Boolean.TRUE.equals(req.getAll()) ? this.getBatchEditDataCaseIds(clearData.getId(),req.getOwner())
                                                                : req.getCaseIds();

        //全量清空
        if(CollectionUtils.isEmpty(caseIds)){
            return;
        }
        this.deleteByCaseIdsAndParamKey(caseIds,clearData.getParamKey());
    }

}
