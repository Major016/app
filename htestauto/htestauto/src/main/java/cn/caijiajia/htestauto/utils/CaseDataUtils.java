package cn.caijiajia.htestauto.utils;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.domain.CaseData;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.api.NestedParameter;
import cn.caijiajia.htestauto.dto.api.Parameter;
import cn.caijiajia.htestauto.dto.enums.CaseDataSourceEnum;
import cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum;
import cn.caijiajia.htestauto.dto.enums.ValueTypeEnum;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/28
 */
public class CaseDataUtils {

    private CaseDataUtils() {}

    public static CaseDataVO setCaseDataVO(Long caseId, String env, CaseData caseData, Parameter parameter,
                                           PassValueFromTypeEnum fromTypeEnum) {

        CaseDataVO result = new CaseDataVO();
        result.setCaseId(caseId);
        result.setEnv(env);
        if (fromTypeEnum != null) {
            result.setFromType(fromTypeEnum.getCode());
        }
        result.setName(parameter.getName());
        result.setRequired(parameter.getRequired());
        result.setType(parameter.getType());
        result.setParamKey(parameter.getKey());
        result.setDefaultValue(parameter.getDefaultValue());
        result.setExample(parameter.getExample());
        result.setDescription(parameter.getDescription());
        if (caseData != null) {
            result.setParentKey(caseData.getParentKey());
            result.setParamSeq(caseData.getParamSeq());
            result.setParamValue(caseData.getParamValue());
            result.setValueType(caseData.getValueType());
            if (StringUtils.isNotEmpty(caseData.getValueDetail())) {
                result.setValueDetail(JSON.parseObject(caseData.getValueDetail(), ValueDetailDTO.class));
            }
        }
        return result;
    }

    /**
     * @param caseId
     * @param env
     * @param caseData  caseDataVO的当面节点-或者在caseData表的当前节点
     * @param caseDataVO 当前节点定义
     * @param fromTypeEnum
     * @return
     */
    public static CaseDataVO setCaseDataV2(Long caseId, String env, CaseData caseData, CaseDataVO caseDataVO,
                                           PassValueFromTypeEnum fromTypeEnum) {
        CaseDataVO newCaseDataVO = JSON.parseObject(JSON.toJSONString(caseDataVO), CaseDataVO.class);
        newCaseDataVO.setCaseId(caseId);
        newCaseDataVO.setEnv(env);
        if (fromTypeEnum != null) {
            newCaseDataVO.setFromType(fromTypeEnum.getCode());
        }
        if (caseData != null) {
            newCaseDataVO.setParentKey(caseData.getParentKey());
            newCaseDataVO.setParamSeq(caseData.getParamSeq());
            newCaseDataVO.setParamValue(caseData.getParamValue());
            newCaseDataVO.setValueType(caseData.getValueType());
            if (StringUtils.isNotEmpty(caseData.getValueDetail())) {
                newCaseDataVO.setValueDetail(JSON.parseObject(caseData.getValueDetail(), ValueDetailDTO.class));
            }
        }
        return newCaseDataVO;
    }

    public static CaseDataVO setCaseDataFromApi(Long caseId, String env, CaseDataVO caseDataVO,
                                           PassValueFromTypeEnum fromTypeEnum,String parentKey, Long time) {
        CaseDataVO newCaseDataVO = JSON.parseObject(JSON.toJSONString(caseDataVO), CaseDataVO.class);
        newCaseDataVO.setCaseId(caseId);
        newCaseDataVO.setEnv(env);
        if (fromTypeEnum != null) {
            newCaseDataVO.setFromType(fromTypeEnum.getCode());
        }
        newCaseDataVO.setParentKey(parentKey);
        newCaseDataVO.setParamSeq(time);
//            newCaseDataVO.setParamValue(caseData.getParamValue());
        newCaseDataVO.setValueType(ValueTypeEnum.CONSTANT.getCode());
        //source(CaseDataSourceEnum.API.getCode())

        return newCaseDataVO;
    }
    /** apicenter中接口参数，处理为前端需要的格式
     * @param caseId 用例ID
     * @param env 环境
     * @param name 名称
     * @param parameters 参数列表
     * @param paramKeyMap 参数key对应的数据
     *
     * */
    public static CaseDataVO buildCommonParam(Long caseId, String env, List<? extends Parameter> parameters, String name,
                                              Map<String, CaseData> paramKeyMap, PassValueFromTypeEnum fromTypeEnum,
                                              List<CaseData> entryParamList, Map<String, String> entryParamKeyAndName) {
        //填充数据
        CaseDataVO caseDataVO = new CaseDataVO();
        caseDataVO.setCaseId(caseId);
        caseDataVO.setParamKey(HTestAutoUtils.getUUIDPrefix());
        caseDataVO.setName(name);
        caseDataVO.setType("object");
        if (fromTypeEnum != null) {
            caseDataVO.setFromType(fromTypeEnum.getCode());
        }
        List<CaseDataVO> children = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(entryParamList)) {
            entryParamList.forEach(caseData -> {
                String paramKey = caseData.getParamKey();
                String paramName = entryParamKeyAndName.get(paramKey);
                Parameter parameter = new Parameter();
                parameter.setName(paramName);
                parameter.setRequired(Boolean.TRUE);
                parameter.setType("string");
                parameter.setKey(paramKey);
                children.add(setCaseDataVO(caseId, env, caseData, parameter, fromTypeEnum));
            });
        }
        parameters.forEach(parameter -> {
            String key = parameter.getKey();
            children.add(setCaseDataVO(caseId, env, paramKeyMap.get(key), parameter, fromTypeEnum));
        });
        if (CollectionUtils.isEmpty(children)) {
            return null;
        }
        caseDataVO.setChildren(children);
        return caseDataVO;
    }

    /** 接口定义中header，和入口中的header参数，合并
     * 处理header、cookie、path、query
     * */
    public static CaseDataVO buildCommonReqParamV2(String apiId, Long caseId, String env, String name,
                                                   Map<String, CaseData> paramKeyMap, CaseDataVO caseDataVO,
                                                   PassValueFromTypeEnum fromTypeEnum, List<CaseData> entryParamList,
                                                   Map<String, String> entryParamKeyAndName) {
        if (caseDataVO == null && CollectionUtils.isEmpty(entryParamList)) {
            //接口定义中没有，同时入口中也没有
            return null;
        }
        if (caseDataVO != null) {
            CaseDataVO newDataVO = JSON.parseObject(JSON.toJSONString(caseDataVO), CaseDataVO.class);
            newDataVO.setEnv(env);
            newDataVO.setCaseId(caseId);
            //接口定义中存在
            List<CaseDataVO> children = CollectionUtils.isEmpty(caseDataVO.getChildren()) ? new ArrayList<>() : caseDataVO.getChildren();
            buildCaseData(caseId, env, children, paramKeyMap, fromTypeEnum);
            if (CollectionUtils.isNotEmpty(entryParamList)) {
                //入口中也存在，将入口中的，合并到一起。根据caseData，填充数据
                List<CaseDataVO> entryCaseDataVOList = buildCaseDataVO(caseId, env, entryParamList, entryParamKeyAndName, fromTypeEnum);
                children.addAll(entryCaseDataVOList);
            }
            newDataVO.setChildren(children);
            return newDataVO;
        } else {
            //接口定义中不存在
            if (CollectionUtils.isNotEmpty(entryParamList)) {
                //入口中存在。根据caseData，填充数据
                List<CaseDataVO> entryCaseDataVOList = buildCaseDataVO(caseId, env, entryParamList, entryParamKeyAndName, fromTypeEnum);
                //构造新的caseDataVO
                CaseDataVO newCaseDataVO = new CaseDataVO();
                newCaseDataVO.setCaseId(caseId);
                newCaseDataVO.setEnv(env);
                newCaseDataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/" + name));
                newCaseDataVO.setName(name);
                newCaseDataVO.setType("object");
                newCaseDataVO.setFromType(fromTypeEnum.getCode());
                newCaseDataVO.setChildren(entryCaseDataVOList);
                return newCaseDataVO;
            }
        }
        return null;
    }

    private static void buildCaseData(Long caseId, String env, List<CaseDataVO> caseDataVOList,
                               Map<String, CaseData> paramKeyMap, PassValueFromTypeEnum fromTypeEnum) {
        for (CaseDataVO caseDataVO : caseDataVOList) {
            caseDataVO.setCaseId(caseId);
            caseDataVO.setEnv(env);
            caseDataVO.setValueType(ValueTypeEnum.CONSTANT.getCode());
            CaseData caseData = paramKeyMap.getOrDefault(caseDataVO.getParamKey(), null);
            if (caseData != null) {
                caseDataVO.setParamValue(caseData.getParamValue());
                caseDataVO.setFromType(fromTypeEnum.getCode());
                caseDataVO.setValueType(caseData.getValueType());
                caseDataVO.setParamSeq(caseData.getParamSeq());
                caseDataVO.setParentKey(caseData.getParentKey());
                caseDataVO.setValueDetail(JSON.parseObject(caseData.getValueDetail(), ValueDetailDTO.class));
            }
        }
    }

    private static List<CaseDataVO> buildCaseDataVO(Long caseId, String env, List<CaseData> caseDataList,
                                       Map<String, String> entryParamKeyAndName, PassValueFromTypeEnum fromTypeEnum) {
        return caseDataList.stream().map(caseData -> {
            CaseDataVO caseDataVO1 = new CaseDataVO();
            caseDataVO1.setCaseId(caseId);
            caseDataVO1.setEnv(env);
            caseDataVO1.setParamKey(caseData.getParamKey());
            caseDataVO1.setValueType(caseData.getValueType());
            caseDataVO1.setName(entryParamKeyAndName.get(caseData.getParamKey()));
            caseDataVO1.setType("string");
            caseDataVO1.setFromType(fromTypeEnum.getCode());
            caseDataVO1.setParamValue(caseData.getParamValue());
            caseDataVO1.setValueDetail(JSON.parseObject(caseData.getValueDetail(), ValueDetailDTO.class));
            caseDataVO1.setParamSeq(caseData.getParamSeq());
            caseDataVO1.setParentKey(caseData.getParentKey());
            return caseDataVO1;
        }).collect(Collectors.toList());
    }

    /** apicenter中接口的响应参数，处理为前端需要的格式
     * @param caseId 用例ID
     * @param env 环境
     * @param name 名称
     * @param parameters 参数列表
     *
     * */
    public static CaseDataVO buildRespParam(Long caseId, String env, List<? extends Parameter> parameters,
                                            String name, PassValueFromTypeEnum fromTypeEnum, List<CaseData> entryParamList,
                                            Map<String, String> entryParamKeyAndName) {
        //填充数据
        CaseDataVO caseDataVO = new CaseDataVO();
        caseDataVO.setParamKey(HTestAutoUtils.getUUIDPrefix());
        caseDataVO.setName(name);
        if (fromTypeEnum != null) {
            caseDataVO.setFromType(fromTypeEnum.getCode());
        }
        caseDataVO.setType("object");
        List<CaseDataVO> children = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(entryParamList)) {
            entryParamList.forEach(caseData -> {
                String paramKey = caseData.getParamKey();
                String paramName = entryParamKeyAndName.get(paramKey);
                Parameter parameter = new Parameter();
                parameter.setName(paramName);
                parameter.setRequired(Boolean.TRUE);
                parameter.setType("string");
                parameter.setKey(paramKey);
                parameter.setDefaultValue(paramName);
                children.add(setCaseDataVO(caseId, env, caseData, parameter, fromTypeEnum));
            });
        }

        parameters.forEach(parameter -> children.add(setCaseDataVO(caseId, env, null, parameter, fromTypeEnum)));
        caseDataVO.setChildren(children);
        return caseDataVO;
    }

    public static List<CaseDataVO> buildSimpleCaseData(String env, List<? extends Parameter> parameterList,
                                                 PassValueFromTypeEnum fromTypeEnum) {
        return parameterList.stream().map(parameter -> buildSimpleCaseData(env, parameter, fromTypeEnum)).collect(Collectors.toList());
    }

    public static <T extends Parameter> CaseDataVO buildSimpleCaseData(String env, T parameter, PassValueFromTypeEnum fromTypeEnum) {
        CaseDataVO result = new CaseDataVO();
        //参数属性复制，复制补充的接口字段
        BeanUtils.copyProperties(parameter,result);
        result.setEnv(env);
        if (fromTypeEnum != null) {
            result.setFromType(fromTypeEnum.getCode());
        }
        result.setName(parameter.getName());
        result.setRequired(parameter.getRequired());
        result.setType(parameter.getType());
        result.setDefaultValue(parameter.getDefaultValue());
        result.setExample(parameter.getExample());
        result.setDescription(parameter.getDescription());
        if (parameter instanceof NestedParameter) {
            result.setIsRoot(((NestedParameter) parameter).getIsRoot());
            result.setIsItems(((NestedParameter) parameter).getIsItems());
        }
        return result;
    }
}
