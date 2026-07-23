package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.domain.StandardMockRespData;
import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum;
import cn.caijiajia.htestauto.dto.enums.ValueTypeEnum;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/21 15:55
 **/
public class MockRespDataUtils {

    public static CaseDataVO setRespDataV2(Long sceneId, String env, StandardMockRespData caseData, CaseDataVO caseDataVO,
                                           PassValueFromTypeEnum fromTypeEnum) {
        CaseDataVO newCaseDataVO = JSON.parseObject(JSON.toJSONString(caseDataVO), CaseDataVO.class);
        newCaseDataVO.setSceneId(sceneId);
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
    public static CaseDataVO setRespDataFromApi(Long sceneId, String env, CaseDataVO caseDataVO,
                                                PassValueFromTypeEnum fromTypeEnum,String parentKey, Long time) {
        CaseDataVO newCaseDataVO = JSON.parseObject(JSON.toJSONString(caseDataVO), CaseDataVO.class);
        newCaseDataVO.setSceneId(sceneId);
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

    /** 接口定义中header，和入口中的header参数，合并
     * 处理header、cookie、path、query
     * */
    public static CaseDataVO buildResParam(String apiId, Long sceneId, String env, String name,
                                                   Map<String, StandardMockRespData> paramKeyMap, CaseDataVO caseDataVO,
                                                   PassValueFromTypeEnum fromTypeEnum, List<StandardMockRespData> entryParamList,
                                                   Map<String, String> entryParamKeyAndName) {
        if (caseDataVO == null && CollectionUtils.isEmpty(entryParamList)) {
            //接口定义中没有，同时入口中也没有
            return null;
        }
        if (caseDataVO != null) {
            CaseDataVO newDataVO = JSON.parseObject(JSON.toJSONString(caseDataVO), CaseDataVO.class);
            newDataVO.setEnv(env);
            newDataVO.setSceneId(sceneId);
            //接口定义中存在
            List<CaseDataVO> children = CollectionUtils.isEmpty(caseDataVO.getChildren()) ? new ArrayList<>() : caseDataVO.getChildren();
            buildCaseData(sceneId, env, children, paramKeyMap, fromTypeEnum);

            //入口中也存在，将入口中的，合并到一起。根据caseData，填充数据
            if (CollectionUtils.isNotEmpty(entryParamList)) {
                List<CaseDataVO> entryCaseDataVOList = buildCaseDataVO(sceneId, env, entryParamList, entryParamKeyAndName, fromTypeEnum);
                children.addAll(entryCaseDataVOList);
            }
            newDataVO.setChildren(children);
            return newDataVO;
        } else {
            //接口定义中不存在
            if (CollectionUtils.isNotEmpty(entryParamList)) {
                //入口中存在。根据caseData，填充数据
                List<CaseDataVO> entryCaseDataVOList = buildCaseDataVO(sceneId, env, entryParamList, entryParamKeyAndName, fromTypeEnum);
                //构造新的caseDataVO
                CaseDataVO newCaseDataVO = new CaseDataVO();
                newCaseDataVO.setSceneId(sceneId);
                newCaseDataVO.setEnv(env);
                newCaseDataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" +  name));
                newCaseDataVO.setName(name);
                newCaseDataVO.setType("object");
                newCaseDataVO.setFromType(fromTypeEnum.getCode());
                newCaseDataVO.setChildren(entryCaseDataVOList);
                return newCaseDataVO;
            }
        }
        return null;
    }

    public static void buildCaseData(Long sceneId, String env, List<CaseDataVO> caseDataVOList,
                                      Map<String, StandardMockRespData> paramKeyMap, PassValueFromTypeEnum fromTypeEnum) {
        for (CaseDataVO caseDataVO : caseDataVOList) {
            caseDataVO.setSceneId(sceneId);
            caseDataVO.setEnv(env);
            caseDataVO.setValueType(ValueTypeEnum.CONSTANT.getCode());
            StandardMockRespData caseData = paramKeyMap.getOrDefault(caseDataVO.getParamKey(), null);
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

    private static List<CaseDataVO> buildCaseDataVO(Long sceneId, String env, List<StandardMockRespData> caseDataList,
                                                    Map<String, String> entryParamKeyAndName, PassValueFromTypeEnum fromTypeEnum) {
        return caseDataList.stream().map(caseData -> {
            CaseDataVO caseDataVO1 = new CaseDataVO();
            caseDataVO1.setSceneId(sceneId);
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

}
