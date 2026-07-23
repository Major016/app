package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.AddAssertReq;
import cn.caijiajia.htestauto.common.req.AddPassValueReq;
import cn.caijiajia.htestauto.common.req.QueryCaseAssertReq;
import cn.caijiajia.htestauto.common.req.QueryCasePassValueReq;
import cn.caijiajia.htestauto.common.vo.CasePassAssertInfoVO;
import cn.caijiajia.htestauto.common.vo.CasePassValueVO;
import cn.caijiajia.htestauto.common.vo.web.SectionStepContentVO;
import cn.caijiajia.htestauto.common.vo.web.StepFieldVO;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.contant.CommonConstant;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseDataAssertMapper;
import cn.caijiajia.htestauto.mapper.CaseInfoMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.PageUtils;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@Service
@Slf4j
public class CaseDataAssertService {

    @Resource
    private CaseDataAssertMapper caseDataAssertMapper;

    @Resource
    private CaseInfoMapper caseInfoMapper;

    @Resource
    private FlowSubCaseService flowSubCaseService;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private CaseDataService caseDataService;

    @Resource
    private StepFieldService stepFieldService;

    @Resource
    private TestSectionStepService stepService;

    public Integer getCurrMaxSort(Long caseId, String env, Integer type) {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andEqual(CaseDataAssert::getCaseId, caseId);
        condition.and().andEqual(CaseDataAssert::getEnv, env);
        if (type != null) {
            condition.and().andEqual(CaseDataAssert::getType, type);
        }
        Hints<CaseDataAssert> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        List<CaseDataAssert> assertList = caseDataAssertMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(assertList)) {
            return 0;
        }
        return assertList.get(assertList.size()-1).getSort();
    }

    /** 获取指定ID集合的最小sort */
    private Integer getMinSort(List<Long> ids) {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andIn(CaseDataAssert::getId, ids);
        Hints<CaseDataAssert> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        List<CaseDataAssert> assertList = caseDataAssertMapper.findAllByConditionHints(condition, hints);
        return assertList.get(0).getSort();
    }

    public void sortPassAndAssert(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        int start = getMinSort(ids);
        for (Long id : ids) {
            CaseDataAssert dataAssert = new CaseDataAssert();
            dataAssert.setId(id);
            dataAssert.setSort(start);
            caseDataAssertMapper.updateByPrimaryKey(dataAssert);
            start++;
        }
    }

    /** 新增传值或者检查点 */
    public Long add(CaseDataAssert caseDataAssert) {
        caseDataAssert.setCreatedBy(ParameterThreadLocal.getName());
        caseDataAssert.setUpdatedBy(ParameterThreadLocal.getName());
        caseDataAssertMapper.save(caseDataAssert);
        return caseDataAssert.getId();
    }

    /** 用例新增传值 */
    public Long addPassValue(AddPassValueReq req) {

        //todo 需要判断该步骤是否为一般传值，避免一般传值步骤在保存传值时被改为传值步骤
        checkPassCheck(req.getStepId());

        CaseDataAssert dataAssert = new CaseDataAssert();
        BeanUtils.copyProperties(req, dataAssert);
        dataAssert.setType(CaseAssertTypeEnum.PASS.getCode());
        //设置复合型传值数据格式
        CaseAssertValueDetailDTO passValueDetailDTO = new CaseAssertValueDetailDTO();
        passValueDetailDTO.setValue(req.getValue());
        passValueDetailDTO.setValueType(req.getValueType());

        //设置传值
        //当item是当前变量，需要设置source=caseId，fromId=参数key，extra=fromType(用于标记参数来源，方便执行引擎获取参数值)
        ValueDetailDTO valueDetailDTO = req.getValueDetail();
        if (ValueTypeEnum.COMPLEX.getCode().equals(req.getValueType()) && valueDetailDTO != null) {
            this.setPassCheckDetailExtra(req.getCaseId(), req.getFromId(), req.getFromType(), valueDetailDTO);
            passValueDetailDTO.setValueDetail(valueDetailDTO);
            dataAssert.setOperatorLogicDetail(JSON.toJSONString(passValueDetailDTO));
        } else {
            dataAssert.setOperatorLogicDetail(JSON.toJSONString(passValueDetailDTO));
        }
        Integer curMaxSort = this.getCurrMaxSort(req.getCaseId(), req.getEnv(), null);
        dataAssert.setSort(curMaxSort + 1);

        //todo 需要判断该步骤是否为一般步骤传值，避免一般传值步骤在保存传值时被改为传值步骤
        checkPassCheck(req.getStepId());
        return this.add(dataAssert);
    }

    public void checkPassCheck(Long stepId) {

        if(stepId==null){
            return;
        }

        TestSectionStep step = stepService.findByPrimaryKey(stepId);
        if(step==null){
            throw new HTestAutoException("步骤不存在，请检查接口参数stepId是否正确！");
        }
        if (StepAssertTypeEnum.STEP_PASS.getCode().equals(step.getAssertType())){
            throw new HTestAutoException("该步骤为传值步骤，无法新增一般传值参数！");
        }
    }
    /** 修改用例传值
     * @param id ID
     * @param req 修改的参数
     * */
    public void updatePassValue(Long id, AddPassValueReq req) {
        CaseDataAssert dataAssert = new CaseDataAssert();
        BeanUtils.copyProperties(req, dataAssert);
        dataAssert.setId(id);
        //设置复合型传值数据格式
        CaseAssertValueDetailDTO passValueDetailDTO = new CaseAssertValueDetailDTO();
        if (StringUtils.isNotEmpty(req.getValue())) {
            passValueDetailDTO.setValue(req.getValue());
            passValueDetailDTO.setValueType(req.getValueDetail() == null ? ValueTypeEnum.CONSTANT.getCode() : ValueTypeEnum.COMPLEX.getCode());
            //设置传值
            //当item是当前变量，需要设置source=caseId，fromId=参数key，extra=fromType(用于标记参数来源，方便执行引擎获取参数值)
            ValueDetailDTO valueDetailDTO = req.getValueDetail();
            if (valueDetailDTO != null) {
                this.setPassCheckDetailExtra(req.getCaseId(), req.getFromId(), req.getFromType(), valueDetailDTO);
                passValueDetailDTO.setValueDetail(valueDetailDTO);
            }
            dataAssert.setOperatorLogicDetail(JSON.toJSONString(passValueDetailDTO));
        }
        dataAssert.setUpdatedBy(ParameterThreadLocal.getName());
        caseDataAssertMapper.updateByPrimaryKey(dataAssert);
    }

    /** 新增检查点 */
    public Long addCheck(AddAssertReq req) {
        CaseDataAssert dataAssert = new CaseDataAssert();
        BeanUtils.copyProperties(req, dataAssert);
        dataAssert.setType(CaseAssertTypeEnum.CHECK.getCode());
        //设置预期值
        //当item是当前变量，需要设置source=caseId，fromId=参数key，extra=fromType(用于标记参数来源，方便执行引擎获取参数值)
        CaseAssertValueDetailDTO expectLogic = req.getExpectLogic();
        if (expectLogic.getValueDetail() != null) {
            ValueDetailDTO valueDetailDTO1 = expectLogic.getValueDetail();
            this.setPassCheckDetailExtra(req.getCaseId(), req.getFromId(), req.getFromType(), valueDetailDTO1);
            expectLogic.setValueDetail(valueDetailDTO1);
        }
        dataAssert.setExpectLogicDetail(JSON.toJSONString(expectLogic));
        //设置运算逻辑
        CaseAssertValueDetailDTO operatorLogic = req.getOperatorLogic();
        if (operatorLogic.getValueDetail() != null) {
            ValueDetailDTO valueDetailDTO2 = operatorLogic.getValueDetail();
            this.setPassCheckDetailExtra(req.getCaseId(), req.getFromId(), req.getFromType(), valueDetailDTO2);
            operatorLogic.setValueDetail(valueDetailDTO2);
        }
        dataAssert.setOperatorLogicDetail(JSON.toJSONString(operatorLogic));
        Integer curMaxSort = this.getCurrMaxSort(req.getCaseId(), req.getEnv(), null);
        dataAssert.setSort(curMaxSort + 1);
        return this.add(dataAssert);
    }

    /** 修改检查点 */
    public void updateCheck(Long id, AddAssertReq req) {
        CaseDataAssert dataAssert = new CaseDataAssert();
        BeanUtils.copyProperties(req, dataAssert);
        dataAssert.setId(id);
        if (req.getExpectLogic() != null) {
            //设置预期值
            //当item是当前变量，需要设置source=caseId，fromId=参数key，extra=fromType(用于标记参数来源，方便执行引擎获取参数值)
            CaseAssertValueDetailDTO expectLogic = req.getExpectLogic();
            if (expectLogic.getValueDetail() != null) {
                ValueDetailDTO valueDetailDTO = expectLogic.getValueDetail();
                this.setPassCheckDetailExtra(req.getCaseId(), req.getFromId(), req.getFromType(), valueDetailDTO);
                expectLogic.setValueDetail(valueDetailDTO);
            }
            dataAssert.setExpectLogicDetail(JSON.toJSONString(expectLogic));
        }
        //设置运算逻辑
        if (req.getOperatorLogic() != null) {
            CaseAssertValueDetailDTO operatorDetailDTO = req.getOperatorLogic();
            if (operatorDetailDTO.getValueDetail() != null) {
                //当item是当前变量，需要设置source=caseId，fromId=参数key，extra=fromType(用于标记参数来源，方便执行引擎获取参数值)
                ValueDetailDTO valueDetailDTO = operatorDetailDTO.getValueDetail();
                this.setPassCheckDetailExtra(req.getCaseId(), req.getFromId(), req.getFromType(), valueDetailDTO);
                operatorDetailDTO.setValueDetail(valueDetailDTO);
            }
            dataAssert.setOperatorLogicDetail(JSON.toJSONString(operatorDetailDTO));
        }
        dataAssert.setUpdatedBy(ParameterThreadLocal.getName());
        caseDataAssertMapper.updateByPrimaryKey(dataAssert);
    }

    /** 根据用例ID查询
     * @param caseId   用例ID
     * @param env      环境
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

    /** 查询指定用例的传值和检查点 */
    public PageInfo<CasePassAssertInfoVO> getCaseAssertInfoList(QueryCaseAssertReq req) {
        CaseAssertTypeEnum typeEnum = req.getType() == null ? null : CaseAssertTypeEnum.getByCode(req.getType());
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<CaseDataAssert> assertList = this.getByCaseId(req.getCaseId(), req.getEnv(), typeEnum);
        PageInfo<CaseDataAssert> assertPageInfo = CommonRespUtils.buildPageResult(assertList);

        PageInfo<CasePassAssertInfoVO> result = new PageInfo<>();
        BeanUtils.copyProperties(assertPageInfo, result);

        List<CasePassAssertInfoVO> assertInfoVOList = new ArrayList<>();
        assertList.forEach(caseDataAssert -> {
            CasePassAssertInfoVO casePassAssertInfoVO = new CasePassAssertInfoVO();
            BeanUtils.copyProperties(caseDataAssert, casePassAssertInfoVO);
            casePassAssertInfoVO.setValue("");
            if (CaseAssertTypeEnum.PASS.getCode().equals(caseDataAssert.getType())) {
                casePassAssertInfoVO.setNameOrExpect(caseDataAssert.getName());
            }
            if (StringUtils.isNotEmpty(caseDataAssert.getExpectLogicDetail())) {
                CaseAssertValueDetailDTO expectLogic = JSON.parseObject(caseDataAssert.getExpectLogicDetail(), CaseAssertValueDetailDTO.class);
                casePassAssertInfoVO.setExpectLogicDetail(expectLogic);
                casePassAssertInfoVO.setNameOrExpect(expectLogic.getValue());
            }
            if (StringUtils.isNotEmpty(caseDataAssert.getOperatorLogicDetail())) {
                casePassAssertInfoVO.setOperatorLogicDetail(JSON.parseObject(caseDataAssert.getOperatorLogicDetail(), CaseAssertValueDetailDTO.class));
            }
            assertInfoVOList.add(casePassAssertInfoVO);
        });
        result.setList(assertInfoVOList);
        return result;
    }

    /** 根据ID查询 */
    public CasePassAssertInfoVO getById(Long id) {
        CaseDataAssert dataAssert = caseDataAssertMapper.findByPrimaryKey(id);
        CasePassAssertInfoVO result = new CasePassAssertInfoVO();
        BeanUtils.copyProperties(dataAssert, result);
        result.setValue("");
        if (StringUtils.isNotEmpty(dataAssert.getExpectLogicDetail())) {
            result.setExpectLogicDetail(JSON.parseObject(dataAssert.getExpectLogicDetail(), CaseAssertValueDetailDTO.class));
        }
        if (StringUtils.isNotEmpty(dataAssert.getOperatorLogicDetail())) {
            result.setOperatorLogicDetail(JSON.parseObject(dataAssert.getOperatorLogicDetail(), CaseAssertValueDetailDTO.class));
        }
        return result;
    }

    /** 复合型编辑器中，查询用例的传值。
     * 当前不是子用例，返回为空
     * 当前为子用例，返回前面的子用例的传值
     *
     * 用例传值计算结果存储到redis, key的格式{flowCaseId}_{传值名称}
     * 若为子用例，则此处为流程用例ID
     * */
    public static final String CASE_PASS_REDIS_KEY_FORMAT = "transfer_%s_%s";
    public PageInfo<CasePassValueVO> getCasePassValue(QueryCasePassValueReq req) {

        CaseInfoDO caseInfoDO = caseInfoMapper.getById(req.getCaseId());

        if (!CaseTypeEnum.SUB.getCode().equals(caseInfoDO.getType())) {
            return CommonRespUtils.buildPageResult(Collections.emptyList());
        }
        //查询前面的子用例
        List<FlowSubCase> preSubCase = flowSubCaseService.getPreSubCase(req.getCaseId());
        List<Long> preSubCaseIds = preSubCase.stream().map(FlowSubCase::getSubCaseId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(preSubCaseIds)) {
            return CommonRespUtils.buildPageResult(Collections.emptyList());
        }
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andEqual(CaseDataAssert::getEnv, req.getEnv());
        condition.and().andEqual(CaseDataAssert::getType, CaseAssertTypeEnum.PASS.getCode());
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(CaseDataAssert::getName, "%" + req.getName() + "%");
        }
        condition.and().andIn(CaseDataAssert::getCaseId, preSubCaseIds);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<CaseDataAssert> passValueList = caseDataAssertMapper.findAllByCondition(condition);
//        List<CasePassValueVO> passValueVOList = passValueList.stream().map(this::convertTo).collect(Collectors.toList());
//        return CommonRespUtils.buildPageResult(passValueVOList);

        //查询该用例的父用例
        FlowSubCase flowSubCase = flowSubCaseService.getFlowSubCase(req.getCaseId());

        Long finalFlowCaseId=(flowSubCase==null)?null:flowSubCase.getCaseId();

        return PageUtils.convertPageResp(passValueList,CasePassValueVO.class,(caseDataAssert, casePassValueVO) -> {

            String redisKey = String.format(CASE_PASS_REDIS_KEY_FORMAT, finalFlowCaseId,caseDataAssert.getName());
            if (Boolean.TRUE.equals(redisUtils.hasKey(redisKey))) {
                casePassValueVO.setActualValue(redisUtils.getKeyValue(redisKey));
            }
        });
    }

    /** 待删除
     * 复合型编辑器中，查询用例的传值。
     * 当前不是子用例，返回该步骤之前的步骤传值
     * 当前为子用例，返回前面的子用例的传值+该步骤之前的传值
     *
     * 用例传值计算结果存储到redis, key的格式{flowCaseId}_{传值名称}
     * 若为子用例，则此处为流程用例ID
     * */
    public PageInfo<CasePassValueVO> getWebCasePassValue(QueryCasePassValueReq req) {

        CaseInfoDO caseInfoDO = caseInfoMapper.getById(req.getCaseId());

        if (!CaseTypeEnum.SUB.getCode().equals(caseInfoDO.getType())) {
            //单用例的传值
            Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
            condition.and().andEqual(CaseDataAssert::getEnv, req.getEnv());
            condition.and().andEqual(CaseDataAssert::getType, CaseAssertTypeEnum.PASS.getCode());
            if (StringUtils.isNotEmpty(req.getName())) {
                condition.and().andLike(CaseDataAssert::getName, "%" + req.getName() + "%");
            }
            condition.and().andIn(CaseDataAssert::getCaseId, req.getCaseId());
            PageHelper.startPage(req.getPageNum(), req.getPageSize());
            List<CaseDataAssert> passValueList = caseDataAssertMapper.findAllByCondition(condition);

            return PageUtils.convertPageResp(passValueList,CasePassValueVO.class,(caseDataAssert, casePassValueVO) -> {

                String redisKey = String.format(CASE_PASS_REDIS_KEY_FORMAT, req.getCaseId(),caseDataAssert.getName());
                if (Boolean.TRUE.equals(redisUtils.hasKey(redisKey))) {
                    casePassValueVO.setActualValue(redisUtils.getKeyValue(redisKey));
                }
            });
        }
        //查询前面的子用例
        List<FlowSubCase> preSubCase = flowSubCaseService.getPreSubCase(req.getCaseId());
        List<Long> preSubCaseIds = preSubCase.stream().map(FlowSubCase::getSubCaseId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(preSubCaseIds)) {
            return CommonRespUtils.buildPageResult(Collections.emptyList());
        }
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andEqual(CaseDataAssert::getEnv, req.getEnv());
        condition.and().andEqual(CaseDataAssert::getType, CaseAssertTypeEnum.PASS.getCode());
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(CaseDataAssert::getName, "%" + req.getName() + "%");
        }
        condition.and().andIn(CaseDataAssert::getCaseId, preSubCaseIds);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<CaseDataAssert> passValueList = caseDataAssertMapper.findAllByCondition(condition);

        //查询该用例的父用例
        FlowSubCase flowSubCase = flowSubCaseService.getFlowSubCase(req.getCaseId());

        Long finalFlowCaseId=(flowSubCase==null)?null:flowSubCase.getCaseId();

        return PageUtils.convertPageResp(passValueList,CasePassValueVO.class,(caseDataAssert, casePassValueVO) -> {

            String redisKey = String.format(CASE_PASS_REDIS_KEY_FORMAT, finalFlowCaseId,caseDataAssert.getName());
            if (Boolean.TRUE.equals(redisUtils.hasKey(redisKey))) {
                casePassValueVO.setActualValue(redisUtils.getKeyValue(redisKey));
            }
        });
    }


    private CasePassValueVO convertTo(CaseDataAssert caseDataAssert) {
        CasePassValueVO result = new CasePassValueVO();
        BeanUtils.copyProperties(caseDataAssert, result);
        return result;
    }

    /** 根据用例ID和环境删除传值和检查点
     * @param caseId 用例ID
     * @param env 环境
     * @param typeEnum 类型
     * */
    public void deleteByCaseId(Long caseId, String env, CaseAssertTypeEnum typeEnum) {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andEqual(CaseDataAssert::getCaseId, caseId);
        if (StringUtils.isNotEmpty(env)) {
            condition.and().andEqual(CaseDataAssert::getEnv, env);
        }
        if (typeEnum != null) {
            condition.and().andEqual(CaseDataAssert::getType, typeEnum.getCode());
        }
        caseDataAssertMapper.delete(condition);
    }

    public void deleteByCaseIdAndFromId(Long caseId,String fromId) {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andEqual(CaseDataAssert::getCaseId, caseId);
        condition.and().andEqual(CaseDataAssert::getFromId, fromId);
        caseDataAssertMapper.delete(condition);
    }
    public void deleteByCaseIdAndFromIds(Long caseId,List<String> fromIds) {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        //避免二者都为null，就会删除整个表数据
        if(caseId==null && CollectionUtils.isEmpty(fromIds)){
            return;
        }
        if(caseId!=null){
            condition.and().andEqual(CaseDataAssert::getCaseId, caseId);
        }

        if (CollectionUtils.isNotEmpty(fromIds)) {
            condition.and().andIn(CaseDataAssert::getFromId, fromIds);
        }
        caseDataAssertMapper.delete(condition);
    }

    //关键字名/函数名/step==<步骤名称>==
    public static final String CASE_PASS_TITLE_FORMAT = "%s==<%s>==";
    public static final String CASE_PASS_TITLE_FORMAT2 = "${%s}==";

    //组装默认断言title
    public String buildAssertTitle(Long stepId){

        //stepContent：组装好的参数名字，包含自定义的参数和函数或关键字name
        SectionStepContentVO stepContent = stepService.getStepContent(stepId);
        List<StepFieldVO> originStepFieldList = stepContent.getStepFieldVOList();

        String format = String.format(CASE_PASS_TITLE_FORMAT, stepContent.getKeyword(), stepContent.getName());
        String format2="";
        if(CollectionUtils.isNotEmpty(originStepFieldList)){

            //当前步骤表达 step==<登录-测试>==${账号}==${记住用户名和密码}==
            //           step==<登录-测试>==11==aaa==
            //           step==<删除>==

            for (StepFieldVO item:originStepFieldList) {
                if(item.getParameterized()!=1){
                    continue;
                }
                format2+=String.format(CASE_PASS_TITLE_FORMAT2,item.getName());
            }
        }

        return format+format2;
    }
    public CaseDataAssert bulidCaseDataAssert(CaseData caseData,String format){

        CaseDataAssert caseDataAssert=new CaseDataAssert();
        caseDataAssert.setCaseId(caseData.getCaseId());
        caseDataAssert.setEnv(caseData.getEnv());
        caseDataAssert.setType(CaseAssertTypeEnum.PASS.getCode());
        caseDataAssert.setTitle(format);
        //传值步骤参数：name=case_data表的value
        caseDataAssert.setName(caseData.getParamValue());
        caseDataAssert.setFromType(PassValueFromTypeEnum.PASS_STEP_PARAM.getCode());
        caseDataAssert.setFromId(caseData.getParamKey());
        CaseAssertValueDetailDTO operatorLogicDetail=new CaseAssertValueDetailDTO();
        operatorLogicDetail.setValueType(ValueTypeEnum.CONSTANT.getCode());
        operatorLogicDetail.setValue("传值");
        caseDataAssert.setOperatorLogicDetail(JSON.toJSONString(operatorLogicDetail));
        return caseDataAssert;
    }
    /** 处理步骤的断言类型由：一般、断言-》传值 */
    public void handleAssert(Integer assertType,List<String> stepFieldIds,Long stepId) {

        //1、删除所有的一般传值和断言case_data_assert
        if(CollectionUtils.isNotEmpty(stepFieldIds)){
            this.deleteByCaseIdAndFromIds(null,stepFieldIds);
        }


        //2、新增所有的传值和断言 case_data_assert
        //2.1 查找所有的stepFieldIds在case_Data中有数据的
        List<CaseData> caseDatas = caseDataService.getCaseDataByStepFieldIds(stepFieldIds);
        if(CollectionUtils.isEmpty(caseDatas)){
            return;
        }
        //2.2 有数据的新增断言
        //组装默认断言title
        String title=buildAssertTitle(stepId);

        for (CaseData caseData : caseDatas) {
            if(StringUtils.isEmpty(caseData.getParamValue())){
                continue;
            }

            this.save(bulidCaseDataAssert(caseData,title));
        }


    }
    public void updateFromType(Integer assertType,List<String> stepFieldIds){

        if(CollectionUtils.isEmpty(stepFieldIds)){
            return;
        }
        List<CaseDataAssert> caseDataAsserts = this.getAllByFromIds(stepFieldIds);
        if(CollectionUtils.isEmpty(caseDataAsserts)){
            return;
        }
        caseDataAsserts.forEach(caseDataAssert -> {
            PassValueFromTypeEnum fromTypeEnum = StepAssertTypeEnum.getPassValueFromTypeEnum(assertType);
            caseDataAssert.setFromType(fromTypeEnum==null?null:fromTypeEnum.getCode());
            this.update(caseDataAssert);
        });

    }

    public List<CaseDataAssert> getAllByFromIds(List<String> fromIds) {
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andIn(CaseDataAssert::getFromId, fromIds);
        return  caseDataAssertMapper.findAllByCondition(condition);
    }

    /**
     * 自动设置本步骤该参数传值--单个设置参数传值
     * 自动创建传值记录【title=当前步骤表达式，name=步骤参数名，from_type=12-传值步骤参数，from_id=步骤参数id，operator_logic_detail={"value":"传值","valueType":1}】
     */
    public void addPassByCaseIdAndStep(Long caseId,Long stepId,CaseData caseData) {

        if(caseData==null||StringUtils.isEmpty(caseData.getParamValue())){
            return;
        }
        //根据stepId 查找所有的参数信息

        this.save(bulidCaseDataAssert(caseData,buildAssertTitle(stepId)));
    }

    /**
     * 自动设置本步骤全部参数传值--批量设置参数传值
     * 自动创建传值记录【title=当前步骤表达式，name=步骤参数名，from_type=12-传值步骤参数，from_id=步骤参数id，operator_logic_detail={"value":"传值","valueType":1}】
     */
    public void addPassByCaseIdAndStep(Long caseId,Long stepId,List<String> stepFieldIds) {

        //组装默认断言title
        String title=buildAssertTitle(stepId);

        for(String stepFieldId : stepFieldIds){

            //获取caseData的值
            CaseData caseData = caseDataService.getDataByKey(caseId, stepFieldId);
            if(caseData==null||StringUtils.isEmpty(caseData.getParamValue())){
                continue;
            }

            this.save(bulidCaseDataAssert(caseData,title));
        }
    }

    public Long save(CaseDataAssert caseDataAssert){

        if(caseDataAssert==null){
            return null;
        }

        //查一下断言信息是否有
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andEqual(CaseDataAssert::getCaseId, caseDataAssert.getCaseId());
        condition.and().andEqual(CaseDataAssert::getFromId, caseDataAssert.getFromId());
        CaseDataAssert oldCaseDataAssert = caseDataAssertMapper.findOne(condition);
        //新增
        if(oldCaseDataAssert==null){
            return this.add(caseDataAssert);
        }
        //更新
        caseDataAssert.setId(oldCaseDataAssert.getId());
        this.update(caseDataAssert);

        return oldCaseDataAssert.getId();
    }

    public void update(CaseDataAssert caseDataAssert){
        caseDataAssert.setUpdatedBy(ParameterThreadLocal.getName());
        caseDataAssert.setUpdatedAt(null);
        caseDataAssertMapper.updateByPrimaryKey(caseDataAssert);
    }

    /** 删除指定传值或检查点 */
    public void deleteById(Long id) {
        caseDataAssertMapper.deleteByPrimaryKey(id);
    }

    /** 新增、修改传值和检查点，当item为变量，且为当前参数值
     * 设置source=caseId，fromId=参数key, extra=fromType
     * */
    private void setPassCheckDetailExtra(Long caseId, String fromId, Integer fromType,
                                         ValueDetailDTO valueDetailDTO) {
        if (ValueDetailTypeEnum.VAR.getAlias().equals(valueDetailDTO.getType())
                && CommonConstant.CURRENT_PARAM.equals(valueDetailDTO.getName())) {
            valueDetailDTO.setSource(String.valueOf(caseId));
            valueDetailDTO.setFromId(fromId);
            valueDetailDTO.setExtra(String.valueOf(fromType));
        }
        if (ValueDetailTypeEnum.REQ_PARAM.getAlias().equals(valueDetailDTO.getType())
                || ValueDetailTypeEnum.REP_PARAM.getAlias().equals(valueDetailDTO.getType())) {
            valueDetailDTO.setSource(String.valueOf(caseId));
        }
        List<ValueDetailDTO> children = valueDetailDTO.getChildren();
        if (CollectionUtils.isNotEmpty(children)) {
            for (ValueDetailDTO child : children) {
                setPassCheckDetailExtra(caseId, fromId, fromType, child);
            }
        }
    }

    public void deleteByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        Condition<CaseDataAssert> condition = new Condition<>(CaseDataAssert.class);
        condition.and().andIn(CaseDataAssert::getCaseId, caseIds);
        caseDataAssertMapper.delete(condition);
//        caseDataAssertMapper.deleteByCaseIds(caseIds);
    }
}
