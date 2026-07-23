package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.common.vo.EntryParamValue;
import cn.caijiajia.htestauto.domain.CaseData;
import cn.caijiajia.htestauto.domain.EntryInfoParam;
import cn.caijiajia.htestauto.dto.EntryParamVO;
import cn.caijiajia.htestauto.dto.enums.CaseDataSourceEnum;
import cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum;
import cn.caijiajia.htestauto.dto.enums.ValueTypeEnum;
import cn.caijiajia.htestauto.mapper.EntryInfoParamMapper;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/4/15
 */
@Service
public class EntryInfoParamService {

    private static final String HOST = "host";

    @Resource
    private EntryInfoParamMapper entryInfoParamMapper;

    /** 查询指定入口的所有参数
     * @return 格式：{paramKey : name}
     * */
    public Map<String, String> getAllParamKeyAndName(Long entryId) {
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        List<EntryInfoParam> paramList = entryInfoParamMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(paramList)) {
            return new HashMap<>();
        }
        return paramList.stream().collect(Collectors.toMap(EntryInfoParam::getParamKey, EntryInfoParam::getName));
    }

    /** 根据参数key查询 */
    public EntryInfoParam getByParamKey(String paramKey) {
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getParamKey, paramKey);
        return entryInfoParamMapper.findOne(condition);
    }

    /** 根据paramKey判断，该参数是否来源于入口
     * 如果是，则返回type
     * */
    public String entryParamExist(Long caseId, String paramKey) {
        EntryInfoParam entryInfoParam = this.getByParamKey(paramKey);
        return entryInfoParam == null ? null : entryInfoParam.getType();
    }

    /** 获取请求入口定义的参数中，支持参数化的参数列表
     * 排除特殊的定义，例如：host
     * */
    public List<EntryInfoParam> getParameterizedList(Long entryId) {
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        condition.and().andEqual(EntryInfoParam::getParameterized, 1);
        condition.and().andNotEqual(EntryInfoParam::getName, HOST);
        return entryInfoParamMapper.findAllByCondition(condition);
    }

    /** 获取请求入口定义的参数中，支持参数化的参数列表
     * 请求中参数
     * */
    public List<EntryInfoParam> getReqParameterizedList(Long entryId) {
        List<EntryInfoParam> paramList = this.getParameterizedList(entryId);
        return paramList.stream()
                .filter(entryInfoParam -> EntryParamTypeEnum.reqTypes().contains(entryInfoParam.getType()))
                .collect(Collectors.toList());
    }

    /** 获取入口定义的参数中，支持参数化的参数列表。并且参数值为空
     * req类型的
     * */
    public List<EntryInfoParam> getReqParameterizedEmptyValue(Long entryId) {
        List<EntryInfoParam> paramList = this.getParameterizedList(entryId);
        return paramList.stream()
                .filter(entryInfoParam -> EntryParamTypeEnum.reqTypes().contains(entryInfoParam.getType()))
                .collect(Collectors.toList());
        /*return paramList.stream()
                .filter(entryInfoParam -> EntryParamTypeEnum.reqTypes().contains(entryInfoParam.getType()) && StringUtils.isEmpty(entryInfoParam.getValue()))
                .collect(Collectors.toList());*/
    }

    public List<EntryParamVO> getRespHeaderParams(Long entryId) {
        List<EntryParamVO> result = new ArrayList<>(8);
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        condition.and().andEqual(EntryInfoParam::getParameterized, 0);
        condition.and().andEqual(EntryInfoParam::getType, EntryParamTypeEnum.RSP_HEADER.getName());
        List<EntryInfoParam> paramList = entryInfoParamMapper.findAllByCondition(condition);
        paramList.forEach(entryInfoParam -> {
            EntryParamVO entryParamVO = EntryParamVO.builder()
                    .entryId(entryId)
                    .parameterized(entryInfoParam.getParameterized())
                    .name(entryInfoParam.getName())
                    .description(entryInfoParam.getDescription())
                    .type(entryInfoParam.getType())
                    .paramKey(entryInfoParam.getParamKey())
                    .value(entryInfoParam.getValue())
                    .build();

            //加上value
            result.add(entryParamVO);
        });
        return result;
    }

    public CaseData buildCaseData(Long caseId, String env, EntryInfoParam entryInfoParam) {
        CaseData caseData = new CaseData();
        String paramKey = entryInfoParam.getParamKey();
        caseData.setCaseId(caseId);
        caseData.setParamKey(paramKey);
        caseData.setEnv(env);
        caseData.setValueType(ValueTypeEnum.CONSTANT.getCode());
        caseData.setSource(CaseDataSourceEnum.ENTRY.getCode());
        caseData.setParamIn(entryInfoParam.getType());
        if (StringUtils.isNotEmpty(entryInfoParam.getValue())) {
            List<EntryParamValue> paramValueList = JSON.parseArray(entryInfoParam.getValue(), EntryParamValue.class);
            List<EntryParamValue> targetEnvValue = paramValueList.stream()
                    .filter(entryParamValue -> env.equals(entryParamValue.getEnv()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(targetEnvValue)) {
                caseData.setParamValue(targetEnvValue.get(0).getValue());
            }
        }
        return caseData;
    }

    public List<CaseData> buildCaseData(Long caseId, String env, List<EntryInfoParam> entryInfoParamList) {
        if (CollectionUtils.isEmpty(entryInfoParamList)) {
            return Collections.emptyList();
        }
        return entryInfoParamList.stream().map(entryInfoParam -> this.buildCaseData(caseId, env, entryInfoParam)).collect(Collectors.toList());
    }

    public List<EntryParamVO> getRespHeaderParams(Long entryId,String env) {
        List<EntryParamVO> result = new ArrayList<>(8);
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        condition.and().andEqual(EntryInfoParam::getParameterized, 0);
        condition.and().andIn(EntryInfoParam::getType, EntryParamTypeEnum.respTypes());
        List<EntryInfoParam> paramList = entryInfoParamMapper.findAllByCondition(condition);
        paramList.forEach(entryInfoParam -> {
            List<EntryParamValue> envValueDTOList = JSON.parseArray(entryInfoParam.getValue(), EntryParamValue.class);
            List<EntryParamValue> targetValueList=new ArrayList<>();
            if(CollectionUtils.isNotEmpty(envValueDTOList)){
                targetValueList = envValueDTOList.stream()
                        .filter(valueDTO -> env.equals(valueDTO.getEnv()))
                        .collect(Collectors.toList());
            }

            EntryParamVO entryParamVO = EntryParamVO.builder()
                    .entryId(entryId)
                    .parameterized(entryInfoParam.getParameterized())
                    .name(entryInfoParam.getName())
                    .value(CollectionUtils.isNotEmpty(targetValueList)?targetValueList.get(0).getValue():null)
                    .description(entryInfoParam.getDescription())
                    .type(entryInfoParam.getType())
                    .paramKey(entryInfoParam.getParamKey())
                    .build();

            result.add(entryParamVO);
        });
        return result;
    }
}
