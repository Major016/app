package cn.caijiajia.htestauto.service.handle;

import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneDetail;
import cn.caijiajia.htestauto.domain.StandardMockRespData;
import cn.caijiajia.htestauto.dto.*;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.service.EntryInfoParamService;
import cn.caijiajia.htestauto.service.mock.MockRespDataService;
import cn.caijiajia.htestauto.service.mock.StandardMockSceneService;
import cn.caijiajia.htestauto.service.parse.ParamParseComp;
import cn.caijiajia.htestauto.utils.HTestAutoUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 15:33
 *
 * 编译响应data值，即计算出每个参数的实际值
 **/

@Component
@Slf4j
public class BuildRespHandle {

    @Resource
    private MockRespDataService mockRespDataService;

    @Resource
    protected ParamParseComp paramParseComp;

    @Resource
    private StandardMockSceneService standardMockSceneService;

    @Autowired
    private EntryInfoParamService entryInfoService;

    public List<CaseDataWithActualVO> buildResp(Long sceneId, String env, MockRespRequest mockRespRequest, String sourceType) {
        List<StandardMockRespData> caseDataDOList = mockRespDataService.getBySceneId(sceneId, null);

        //1.计算每个参数的实际值
        List<ApiRespActualParam> inputActualParamList = new ArrayList<>(32);
        for (StandardMockRespData caseDataDO : caseDataDOList) {
            Object actualValue;
            if (ValueTypeEnum.CONSTANT.getCode().equals(caseDataDO.getValueType())) {
                actualValue = caseDataDO.getParamValue();
            } else {
                ValueDetailResultDTO valueDetailResultDTO = JSON.parseObject(caseDataDO.getValueDetail(), ValueDetailResultDTO.class);
                if(valueDetailResultDTO != null){
                    valueDetailResultDTO.setEnv(env);

                    //传入inputActualParamList，避免引用的请求参数值是复合类型，这样可以得到实际值
                    //传入caseDataDOList，避免引用的的请求参数，排在此参数之下；若排在之下，必须要为常值
                    ValueDetailResultDTO result = paramParseComp.parse(sceneId, valueDetailResultDTO, mockRespRequest, sourceType);
                    actualValue = result.getActualValue();
                }else {
                    actualValue=caseDataDO.getParamValue();
                }
            }
            ApiRespActualParam inputActualParam = new ApiRespActualParam();
            inputActualParam.setSceneId(sceneId);
            inputActualParam.setParamKey(caseDataDO.getParamKey());
            inputActualParam.setParamSeq(caseDataDO.getParamSeq());
            inputActualParam.setEnv(env);
            inputActualParam.setActualValue(actualValue);
            inputActualParamList.add(inputActualParam);
        }

        //2.请求参数中的实际值，格式化保存到log_detail中
        RespParamBuild reqParamBuild = buildRespParamNoParseComp(sceneId, env);
        //设置

        //3.每个请求参数的实际值，保存到redis中
        //redisUtils.setCaseParamValue(String.format(REQ_PARAM_REDIS_KEY_FORMAT, caseId),
        //        JSON.toJSONString(inputActualParamList));


        return buildRespParamWithEntry(inputActualParamList, reqParamBuild);
    }

    //获取api的请求信息，包括入口参数，paramkey、name、value、ValueDetail【复合类型没解析：ValueDetail】

    private RespParamBuild buildRespParamNoParseComp(Long sceneId, String env){

        //1、请求入口的参数 case_info
        StandardMockSceneDetail sceneDetail =  standardMockSceneService.getStandardMockSceneDetail(sceneId);

        //entry_info_param 【name/value】
//        List<EntryParamVO> entryConstantParam = entryInfoService.getRespHeaderParams(sceneDetail.getEntryId(), env);

        List<ApiRespActualParam> actualParamList=new ArrayList<>();
        //1.1 请求入口，resp_header常量
//        List<EntryParamVO> entryConstantParamRespHead = entryConstantParam.stream()
//                .filter(entryParamVO -> EntryParamTypeEnum.RSP_HEADER.getName().equals(entryParamVO.getType()))
//                .collect(Collectors.toList());
//
//        entryConstantParamRespHead.forEach(entryParamVO -> {
//            String key = entryParamVO.getParamKey();
//            ApiRespActualParam actualParam = new ApiRespActualParam();
//            actualParam.setSceneId(sceneId);
//            actualParam.setEnv(env);
//            actualParam.setParamKey(key);
//            actualParam.setActualValue(entryParamVO.getValue());
//            actualParamList.add(actualParam);
//        });

        //1.2 请求入口，resp_cookie常量
//        List<EntryParamVO> entryConstantParamReqCookie = entryConstantParam.stream()
//                .filter(entryParamVO -> EntryParamTypeEnum.RSP_COOKIE.getName().equals(entryParamVO.getType()))
//                .collect(Collectors.toList());
//        entryConstantParamReqCookie.forEach(entryParamVO -> {
//            String key = entryParamVO.getParamKey();
//            ApiRespActualParam actualParam = new ApiRespActualParam();
//            actualParam.setSceneId(sceneId);
//            actualParam.setEnv(env);
//            actualParam.setParamKey(key);
//            actualParam.setActualValue(entryParamVO.getValue());
//            actualParamList.add(actualParam);
//        });

        //2、获取api的请求信息：带有param_key和param_value的 req的列表
        List<CaseDataVO> respDataList = mockRespDataService.getMockApiRespData(sceneId, env);

        //todo 过滤掉op类型为DEL的参数

        //2.1 解析请求中的header、body等参数
//        List<CaseDataVO> headDataVOList = respDataList.stream().filter(caseDataVO -> "header".equals(caseDataVO.getName())).collect(Collectors.toList());
//        List<CaseDataVO> cookieDataVOList = respDataList.stream().filter(caseDataVO -> "cookie".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> bodyDataVOList = respDataList.stream().filter(caseDataVO -> "body".equals(caseDataVO.getName())).collect(Collectors.toList());
//        CaseDataVO httpCodeVO = respDataList.stream().filter(caseDataVO -> "httpCode".equals(caseDataVO.getName())).findFirst().orElse(null);

        //2.2 请求入口中的req_header、req_cookie、req_query 加到caseData中
        //请求入口中req_header，非参赛化的参数不为空，加到caseData head中
        //排除host
//        CaseDataVO newHeadData = null;
//        if (CollectionUtils.isNotEmpty(entryConstantParamRespHead)) {
//            if (CollectionUtils.isNotEmpty(headDataVOList)) {
//                //只存在一个headDataVO对象
//                CaseDataVO headCaseDataVO = headDataVOList.get(0);
//                List<CaseDataVO> allHeadParam = headCaseDataVO.getChildren();
//                entryConstantParamRespHead.forEach(entryParamVO -> {
//                    allHeadParam.add(this.buildEntryConstantParam(sceneId, env, entryParamVO));
//                });
//                //在api-header中补充入口-header
//                headCaseDataVO.setChildren(allHeadParam);
//                newHeadData = headCaseDataVO;
//            } else {
//                //headDataVOList 为空，构造head
//                CaseDataVO newHeadDataVO = new CaseDataVO();
//                newHeadDataVO.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
//                newHeadDataVO.setName("header");
//                newHeadDataVO.setType("object");
//                newHeadDataVO.setParamKey(HTestAutoUtils.getUUIDPrefix());
//
//                List<CaseDataVO> allHeadParam = new ArrayList<>(entryConstantParamRespHead.size());
//                entryConstantParamRespHead.forEach(entryParamVO -> {
//                    allHeadParam.add(this.buildEntryConstantParam(sceneId,env, entryParamVO));
//                });
//                newHeadDataVO.setChildren(allHeadParam);
//                newHeadData = newHeadDataVO;
//            }
//        }
//
//        //请求入口中req_cookie，非参赛化的参数不为空，加到caseData cookie中
//        CaseDataVO newCookieCaseData = null;
//        if (CollectionUtils.isNotEmpty(entryConstantParamReqCookie)) {
//            if (CollectionUtils.isNotEmpty(cookieDataVOList)) {
//                CaseDataVO cookieCaseDataVO = cookieDataVOList.get(0);
//                List<CaseDataVO> allCookieParam = cookieCaseDataVO.getChildren();
//                entryConstantParamReqCookie.forEach(entryParamVO -> {
//                    allCookieParam.add(this.buildEntryConstantParam(sceneId, env, entryParamVO));
//                });
//                cookieCaseDataVO.setChildren(allCookieParam);
//                newCookieCaseData = cookieCaseDataVO;
//            } else {
//                //cookieDataVOList 为空，构造cookie
//                CaseDataVO newCookieDataVO = new CaseDataVO();
//                newCookieDataVO.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
//                newCookieDataVO.setName("cookie");
//                newCookieDataVO.setType("object");
//                newCookieDataVO.setParamKey(HTestAutoUtils.getUUIDPrefix());
//
//                List<CaseDataVO> allCookieParam = new ArrayList<>(entryConstantParamReqCookie.size());
//                entryConstantParamReqCookie.forEach(entryParamVO -> {
//                    allCookieParam.add(this.buildEntryConstantParam(sceneId, env, entryParamVO));
//                });
//                newCookieDataVO.setChildren(allCookieParam);
//                newCookieCaseData = newCookieDataVO;
//            }
//        }

        //3、重新组装请求参数caseData
        List<CaseDataVO> finalReqCaseDataVOList = new ArrayList<>(8);

        //处理httpCode
//        if(httpCodeVO != null){
//            finalReqCaseDataVOList.add(httpCodeVO);
//        }

        //处理header
//        if (CollectionUtils.isNotEmpty(headDataVOList)) {
//            finalReqCaseDataVOList.add(newHeadData == null ? headDataVOList.get(0) : newHeadData);
//        } else {
//            if (newHeadData != null) {
//                finalReqCaseDataVOList.add(newHeadData);
//            }
//        }
//        //处理cookie
//        if (CollectionUtils.isNotEmpty(cookieDataVOList)) {
//            finalReqCaseDataVOList.add(newCookieCaseData == null ? cookieDataVOList.get(0) : newCookieCaseData);
//        } else {
//            if (newCookieCaseData != null) {
//                finalReqCaseDataVOList.add(newCookieCaseData);
//            }
//        }

        //处理body,只有定义
        if (CollectionUtils.isNotEmpty(bodyDataVOList)) {
            finalReqCaseDataVOList.add(bodyDataVOList.get(0));
        }

        RespParamBuild reqParamBuild = new RespParamBuild();
        reqParamBuild.setActualParamList(actualParamList);
        reqParamBuild.setFinalReqCaseDataVOList(finalReqCaseDataVOList);
        return reqParamBuild;

    }

    //合并获取api的请求信息【并回填解析后的actualValue】、请求入口的参数
    private List<CaseDataWithActualVO> buildRespParamWithEntry(List<ApiRespActualParam> actualParamList,RespParamBuild reqParamBuild){

        //1、获取respParamBuild

        //1.1 获取请求入口中的resp_header
        List<ApiRespActualParam> actualEntryParamList = reqParamBuild.getActualParamList();
        //请求入口的和caseData的合并
        actualParamList.addAll(actualEntryParamList);

        //1.2 获取重新组装请求参数caseData
        List<CaseDataVO> finalReqCaseDataVOList = reqParamBuild.getFinalReqCaseDataVOList();

        //2、
        //数组中，paramKey会重复，使用{paramKey}_{paramSeq}作为时间戳
        //2.1 keyActualValueMap 里记录所有的的caseDate和entryInfoParam里的实际值
        Map<String, Object> keyActualValueMap = new HashMap<>(128);
        actualParamList.forEach(actualParam -> {
            if (actualParam.getActualValue() != null) {
                String key = actualParam.getParamSeq() == null ? actualParam.getParamKey() : actualParam.getParamKey() + "_" + actualParam.getParamSeq();
                keyActualValueMap.put(key, actualParam.getActualValue());
            }
        });
        //2.2 根据key，找到实际值，保存数据格式：List<CaseDataWithActualVO>
        String json1 = JSON.toJSONString(finalReqCaseDataVOList);
        //注意看OpType op类型是否序列化，反序列化成功
        List<CaseDataWithActualVO> caseDataWithActualVOList = JSON.parseArray(json1, CaseDataWithActualVO.class);
        log.info("请求参数实际值，caseDataVOList={}", JSON.toJSONString(caseDataWithActualVOList));
        for (CaseDataWithActualVO actualVO : caseDataWithActualVOList) {
            setActualValue(actualVO, keyActualValueMap);
        }

        return caseDataWithActualVOList;

    }

    private void setActualValue(CaseDataWithActualVO actualVO, Map<String, Object> keyActualValueMap) {
        String key = actualVO.getParamSeq() == null ? actualVO.getParamKey() : actualVO.getParamKey() + "_" + actualVO.getParamSeq();
        Object actualValue = keyActualValueMap.getOrDefault(key, null);
        actualVO.setActualValue(actualValue);
        List<CaseDataWithActualVO> children = actualVO.getChildren();
        if (CollectionUtils.isNotEmpty(children)) {
            for (CaseDataWithActualVO child : children) {
                setActualValue(child, keyActualValueMap);
            }
        }
    }

    private CaseDataVO buildEntryConstantParam(Long caseId, String env, EntryParamVO entryParamVO) {
        CaseDataVO caseDataVO = new CaseDataVO();
        caseDataVO.setSceneId(caseId);
        caseDataVO.setEnv(env);
        caseDataVO.setName(entryParamVO.getName());
        caseDataVO.setParamKey(entryParamVO.getParamKey());
        caseDataVO.setType("string");
        caseDataVO.setRequired(true);
        caseDataVO.setValueType(ValueTypeEnum.CONSTANT.getCode());
        caseDataVO.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
        caseDataVO.setParamValue(entryParamVO.getValue());
        caseDataVO.setDefaultValue(entryParamVO.getValue());
        return caseDataVO;
    }




}
