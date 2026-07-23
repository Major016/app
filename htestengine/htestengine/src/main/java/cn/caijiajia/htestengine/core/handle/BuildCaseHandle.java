package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.*;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.domain.*;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ReqParamBuild;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import cn.caijiajia.htestengine.service.*;
import cn.caijiajia.htestengine.utils.EngineStringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.htestengine.constant.RunConstant.REQ_PARAM_REDIS_KEY_FORMAT;
import static cn.caijiajia.htestengine.constant.RunConstant.SUCCESS_CN;

/**
 * @author chenxiao
 * @date 2024/2/4
 * 编译用例。即计算出每个参数的实际值
 */
@Component
@Slf4j
public class BuildCaseHandle extends AbstractHandle<ExecuteMetaDTO, List<CaseDataWithActualVO>> implements InitializingBean {

    @Resource
    private CaseDataService caseDataService;

    @Resource
    private EntryInfoService entryInfoService;

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private HTestAutoService hTestAutoService;

    @Override
    public List<CaseDataWithActualVO> doHandle(Long flowCaseId, Long caseId, ExecuteMetaDTO metaDTO) throws Exception {
        List<CaseDataDO> caseDataDOList = caseDataService.getCaseData(metaDTO.getCaseId(), metaDTO.getEnv());

        //1.计算每个参数的实际值
        List<ApiCaseRespActualParam> inputActualParamList = new ArrayList<>(32);
        for (CaseDataDO caseDataDO : caseDataDOList) {
            Object actualValue;
            if (ValueTypeEnum.CONSTANT.getCode().equals(caseDataDO.getValueType())) {
                actualValue = caseDataDO.getParamValue();
            } else {
                ValueDetailResultDTO valueDetailResultDTO = JSON.parseObject(caseDataDO.getValueDetail(), ValueDetailResultDTO.class);
                if(valueDetailResultDTO != null){
                    valueDetailResultDTO.setEnv(metaDTO.getEnv());
//                  ValueDetailResultDTO result = paramParseComp.parse(flowCaseId, caseId, valueDetailResultDTO);

                    //传入inputActualParamList，避免引用的请求参数值是复合类型，这样可以得到实际值
                    //传入caseDataDOList，避免引用的的请求参数，排在此参数之下；若排在之下，必须要为常值
                    ValueDetailResultDTO result = paramParseComp.parse(flowCaseId, caseId, valueDetailResultDTO,inputActualParamList,caseDataDOList);
                    actualValue = result.getActualValue();
                }else {
                    actualValue=caseDataDO.getParamValue();
                }

            }
            ApiCaseRespActualParam inputActualParam = new ApiCaseRespActualParam();
            inputActualParam.setCaseId(metaDTO.getCaseId());
            inputActualParam.setParamKey(caseDataDO.getParamKey());
            inputActualParam.setParamSeq(caseDataDO.getParamSeq());
            inputActualParam.setEnv(metaDTO.getEnv());
            inputActualParam.setActualValue(actualValue);
            inputActualParamList.add(inputActualParam);

        }

        //2.请求参数中的实际值，格式化保存到log_detail中
//        List<CaseDataWithActualVO> result = buildReqParamWithEntry(metaDTO, inputActualParamList);
        ReqParamBuild reqParamBuild = buildReqParamNoParseComp(metaDTO);
        //设置
        List<CaseDataWithActualVO> result = buildReqParamWithEntry(metaDTO, inputActualParamList, reqParamBuild);
        this.setResult(result);

        //3.每个请求参数的实际值，保存到redis中
        redisUtils.setCaseParamValue(String.format(REQ_PARAM_REDIS_KEY_FORMAT, caseId),
                JSON.toJSONString(inputActualParamList));

        //把实际值放在线程变量中
        this.setInputActualParam(inputActualParamList);

        return result;
    }

    //获取api的请求信息，包括入口参数，paramkey、name、value、ValueDetail【复合类型没解析：ValueDetail】

    private ReqParamBuild buildReqParamNoParseComp(ExecuteMetaDTO metaDTO){

        //1、请求入口的参数 case_info
        CaseInfoDO caseInfoDO = caseInfoService.getById(metaDTO.getCaseId());

        //entry_info_param 【name/value】
        List<EntryParamVO> entryConstantParam = entryInfoService.getEntryConstantReqParam(caseInfoDO.getEntryId(), metaDTO.getEnv());

        List<ApiCaseRespActualParam> actualParamList=new ArrayList<>();
        //1.1 请求入口，req_header常量
        List<EntryParamVO> entryConstantParamReqHead = entryConstantParam.stream()
                .filter(entryParamVO -> EntryParamTypeEnum.REQ_HEADER.getName().equals(entryParamVO.getType()))
                .collect(Collectors.toList());

        entryConstantParamReqHead.forEach(entryParamVO -> {
            String key = entryParamVO.getParamKey();
            ApiCaseRespActualParam actualParam = new ApiCaseRespActualParam();
            actualParam.setCaseId(metaDTO.getCaseId());
            actualParam.setEnv(metaDTO.getEnv());
            actualParam.setParamKey(key);
            actualParam.setActualValue(entryParamVO.getValue());
            actualParamList.add(actualParam);
        });

        //1.2 请求入口，req_cookie常量
        List<EntryParamVO> entryConstantParamReqCookie = entryConstantParam.stream()
                .filter(entryParamVO -> EntryParamTypeEnum.REQ_COOKIE.getName().equals(entryParamVO.getType()))
                .collect(Collectors.toList());
        entryConstantParamReqCookie.forEach(entryParamVO -> {
            String key = entryParamVO.getParamKey();
            ApiCaseRespActualParam actualParam = new ApiCaseRespActualParam();
            actualParam.setCaseId(metaDTO.getCaseId());
            actualParam.setEnv(metaDTO.getEnv());
            actualParam.setParamKey(key);
            actualParam.setActualValue(entryParamVO.getValue());
            actualParamList.add(actualParam);
        });

        //1.3 请求入口，req_query常量
        List<EntryParamVO> entryConstantParamReqQuery = entryConstantParam.stream()
                .filter(entryParamVO -> EntryParamTypeEnum.REQ_QUERY.getName().equals(entryParamVO.getType()))
                .collect(Collectors.toList());
        entryConstantParamReqQuery.forEach(entryParamVO -> {
            String key = entryParamVO.getParamKey();
            ApiCaseRespActualParam actualParam = new ApiCaseRespActualParam();
            actualParam.setCaseId(metaDTO.getCaseId());
            actualParam.setEnv(metaDTO.getEnv());
            actualParam.setParamKey(key);
            actualParam.setActualValue(entryParamVO.getValue());
            actualParamList.add(actualParam);
        });

        List<EntryParamVO> entryConstantParamReqHeadNoHost = entryConstantParamReqHead.stream()
                .filter(entryParamVO -> !"host".equals(entryParamVO.getName()))
                .collect(Collectors.toList());

        //2、获取api的请求信息：带有param_key和param_value的 req的列表
        List<CaseDataVO> reqCaseDataList = hTestAutoService.getApiReqParams(metaDTO.getCaseId(), metaDTO.getEnv());

        //todo 过滤掉op类型为DEL的参数

        //2.1 解析请求中的header、body等参数
        List<CaseDataVO> headDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "header".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> cookieDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "cookie".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> pathDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "path".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> queryDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "query".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> bodyDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "body".equals(caseDataVO.getName())).collect(Collectors.toList());

        //2.2 请求入口中的req_header、req_cookie、req_query 加到caseData中
        //请求入口中req_header，非参赛化的参数不为空，加到caseData head中
        //排除host
        CaseDataVO newHeadData = null;
        if (CollectionUtils.isNotEmpty(entryConstantParamReqHeadNoHost)) {
            if (CollectionUtils.isNotEmpty(headDataVOList)) {
                //只存在一个headDataVO对象
                CaseDataVO headCaseDataVO = headDataVOList.get(0);
                List<CaseDataVO> allHeadParam = headCaseDataVO.getChildren();
                entryConstantParamReqHeadNoHost.forEach(entryParamVO -> {
                    allHeadParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                //在api-header中补充入口-header
                headCaseDataVO.setChildren(allHeadParam);
                newHeadData = headCaseDataVO;
            } else {
                //headDataVOList 为空，构造head
                CaseDataVO newHeadDataVO = new CaseDataVO();
                newHeadDataVO.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
                newHeadDataVO.setName("header");
                newHeadDataVO.setType("object");
                newHeadDataVO.setParamKey(EngineStringUtils.getUUIDPrefix());

                List<CaseDataVO> allHeadParam = new ArrayList<>(entryConstantParamReqHead.size());
                entryConstantParamReqHeadNoHost.forEach(entryParamVO -> {
                    allHeadParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                newHeadDataVO.setChildren(allHeadParam);
                newHeadData = newHeadDataVO;
            }
        }

        //请求入口中req_cookie，非参赛化的参数不为空，加到caseData cookie中
        CaseDataVO newCookieCaseData = null;
        if (CollectionUtils.isNotEmpty(entryConstantParamReqCookie)) {
            if (CollectionUtils.isNotEmpty(cookieDataVOList)) {
                CaseDataVO cookieCaseDataVO = cookieDataVOList.get(0);
                List<CaseDataVO> allCookieParam = cookieCaseDataVO.getChildren();
                entryConstantParamReqCookie.forEach(entryParamVO -> {
                    allCookieParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                cookieCaseDataVO.setChildren(allCookieParam);
                newCookieCaseData = cookieCaseDataVO;
            } else {
                //cookieDataVOList 为空，构造cookie
                CaseDataVO newCookieDataVO = new CaseDataVO();
                newCookieDataVO.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
                newCookieDataVO.setName("cookie");
                newCookieDataVO.setType("object");
                newCookieDataVO.setParamKey(EngineStringUtils.getUUIDPrefix());

                List<CaseDataVO> allCookieParam = new ArrayList<>(entryConstantParamReqCookie.size());
                entryConstantParamReqCookie.forEach(entryParamVO -> {
                    allCookieParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                newCookieDataVO.setChildren(allCookieParam);
                newCookieCaseData = newCookieDataVO;
            }
        }


        //请求入口中req_query，非参赛化的参数不为空，加到caseData query中
        CaseDataVO newQueryData = null;
        if (CollectionUtils.isNotEmpty(entryConstantParamReqQuery)) {
            if (CollectionUtils.isNotEmpty(queryDataVOList)) {
                CaseDataVO queryCaseDataVO = queryDataVOList.get(0);
                List<CaseDataVO> allQueryParam = queryCaseDataVO.getChildren();
                entryConstantParamReqQuery.forEach(entryParamVO -> {
                    allQueryParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                queryCaseDataVO.setChildren(allQueryParam);
                newQueryData = queryCaseDataVO;
            } else {
                //queryDataVOList 为空，构造query
                CaseDataVO newQueryDataVO = new CaseDataVO();
                newQueryDataVO.setFromType(PassValueFromTypeEnum.REQ_PARAM.getCode());
                newQueryDataVO.setName("query");
                newQueryDataVO.setType("object");
                newQueryDataVO.setParamKey(EngineStringUtils.getUUIDPrefix());

                List<CaseDataVO> allQueryParam = new ArrayList<>(entryConstantParamReqQuery.size());
                entryConstantParamReqQuery.forEach(entryParamVO -> {
                    allQueryParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                newQueryDataVO.setChildren(allQueryParam);
                newQueryData = newQueryDataVO;
            }
        }

        //3、重新组装请求参数caseData
        List<CaseDataVO> finalReqCaseDataVOList = new ArrayList<>(8);
        //处理header
        if (CollectionUtils.isNotEmpty(headDataVOList)) {
            finalReqCaseDataVOList.add(newHeadData == null ? headDataVOList.get(0) : newHeadData);
        } else {
            if (newHeadData != null) {
                finalReqCaseDataVOList.add(newHeadData);
            }
        }
        //处理cookie
        if (CollectionUtils.isNotEmpty(cookieDataVOList)) {
            finalReqCaseDataVOList.add(newCookieCaseData == null ? cookieDataVOList.get(0) : newCookieCaseData);
        } else {
            if (newCookieCaseData != null) {
                finalReqCaseDataVOList.add(newCookieCaseData);
            }
        }
        //处理path
        if (CollectionUtils.isNotEmpty(pathDataVOList)) {
            finalReqCaseDataVOList.add(pathDataVOList.get(0));
        }
        //处理query
        if (CollectionUtils.isNotEmpty(queryDataVOList)) {
            finalReqCaseDataVOList.add(newQueryData == null ? queryDataVOList.get(0) : newQueryData);
        } else {
            if (newQueryData != null) {
                finalReqCaseDataVOList.add(newQueryData);
            }
        }
        //处理body
        if (CollectionUtils.isNotEmpty(bodyDataVOList)) {
            finalReqCaseDataVOList.add(bodyDataVOList.get(0));
        }


        ReqParamBuild reqParamBuild = new ReqParamBuild();
        reqParamBuild.setActualParamList(actualParamList);
        reqParamBuild.setFinalReqCaseDataVOList(finalReqCaseDataVOList);
        return reqParamBuild;

    }

    //请求入口的参数
    private List<ApiCaseRespActualParam> buildApiReqEntryParam(ExecuteMetaDTO metaDTO){

         return null;
    }

    //合并获取api的请求信息【并回填解析后的actualValue】、请求入口的参数
    private List<CaseDataWithActualVO> buildReqParamWithEntry(ExecuteMetaDTO metaDTO, List<ApiCaseRespActualParam> actualParamList,ReqParamBuild reqParamBuild){

        //1、获取reqParamBuild


        //1.1 获取请求入口中的req_header、req_cookie、req_query 常量
        List<ApiCaseRespActualParam> actualEntryParamList = reqParamBuild.getActualParamList();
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
        //保存run_log_detail
        log.info("保存请求参数实际值,caseId={},runLogId={}", metaDTO.getCaseId(), metaDTO.getRunLogId());
        RunLogDetail logDetail1 = new RunLogDetail();
        logDetail1.setRunLogId(metaDTO.getRunLogId());
        logDetail1.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
        logDetail1.setType(LogDetailTypeEnum.REQ_PARAM.getCode());
        logDetail1.setContent(JSON.toJSONString(caseDataWithActualVOList, SerializerFeature.DisableCircularReferenceDetect));
        runLogDetailService.saveContentToOss(logDetail1);

        return caseDataWithActualVOList;

    }
    
    /**
     * 请求参数实际值，格式化到log_detail中，包括请求入口中非参数化的参数
     * @param metaDTO
     * @param actualParamList  caseData表中的所有值
     * @return
     */
    private List<CaseDataWithActualVO> buildReqParamWithEntry(ExecuteMetaDTO metaDTO, List<ApiCaseRespActualParam> actualParamList) {
        CaseInfoDO caseInfoDO = caseInfoService.getById(metaDTO.getCaseId());
        //带有param_key和param_value的 req的列表
        List<CaseDataVO> reqCaseDataList = hTestAutoService.getApiReqParams(metaDTO.getCaseId(), metaDTO.getEnv());

        List<EntryParamVO> entryConstantParam = entryInfoService.getEntryConstantReqParam(caseInfoDO.getEntryId(), metaDTO.getEnv());
        //请求入口，req_header常量
        List<EntryParamVO> entryConstantParamReqHead = entryConstantParam.stream()
                .filter(entryParamVO -> EntryParamTypeEnum.REQ_HEADER.getName().equals(entryParamVO.getType()))
                .collect(Collectors.toList());

        List<EntryParamVO> entryConstantParamReqHeadNoHost = entryConstantParamReqHead.stream()
                .filter(entryParamVO -> !"host".equals(entryParamVO.getName()))
                .collect(Collectors.toList());

        entryConstantParamReqHead.forEach(entryParamVO -> {
            String key = entryParamVO.getParamKey();
            ApiCaseRespActualParam actualParam = new ApiCaseRespActualParam();
            actualParam.setCaseId(metaDTO.getCaseId());
            actualParam.setEnv(metaDTO.getEnv());
            actualParam.setParamKey(key);
            actualParam.setActualValue(entryParamVO.getValue());
            actualParamList.add(actualParam);
        });

        //请求入口，req_cookie常量
        List<EntryParamVO> entryConstantParamReqCookie = entryConstantParam.stream()
                .filter(entryParamVO -> EntryParamTypeEnum.REQ_COOKIE.getName().equals(entryParamVO.getType()))
                .collect(Collectors.toList());
        entryConstantParamReqCookie.forEach(entryParamVO -> {
            String key = entryParamVO.getParamKey();
            ApiCaseRespActualParam actualParam = new ApiCaseRespActualParam();
            actualParam.setCaseId(metaDTO.getCaseId());
            actualParam.setEnv(metaDTO.getEnv());
            actualParam.setParamKey(key);
            actualParam.setActualValue(entryParamVO.getValue());
            actualParamList.add(actualParam);
        });

        //请求入口，req_query常量
        List<EntryParamVO> entryConstantParamReqQuery = entryConstantParam.stream()
                .filter(entryParamVO -> EntryParamTypeEnum.REQ_QUERY.getName().equals(entryParamVO.getType()))
                .collect(Collectors.toList());
        entryConstantParamReqQuery.forEach(entryParamVO -> {
            String key = entryParamVO.getParamKey();
            ApiCaseRespActualParam actualParam = new ApiCaseRespActualParam();
            actualParam.setCaseId(metaDTO.getCaseId());
            actualParam.setEnv(metaDTO.getEnv());
            actualParam.setParamKey(key);
            actualParam.setActualValue(entryParamVO.getValue());
            actualParamList.add(actualParam);
        });

        //解析请求中的header、body等参数
        List<CaseDataVO> headDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "header".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> cookieDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "cookie".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> pathDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "path".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> queryDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "query".equals(caseDataVO.getName())).collect(Collectors.toList());
        List<CaseDataVO> bodyDataVOList = reqCaseDataList.stream().filter(caseDataVO -> "body".equals(caseDataVO.getName())).collect(Collectors.toList());

        //请求入口中的req_header、req_cookie、req_query 加到caseData中
        //请求入口中req_header，非参赛化的参数不为空，加到caseData head中
        //排除host
        CaseDataVO newHeadData = null;
        if (CollectionUtils.isNotEmpty(entryConstantParamReqHeadNoHost)) {
            if (CollectionUtils.isNotEmpty(headDataVOList)) {
                CaseDataVO headCaseDataVO = headDataVOList.get(0);
                List<CaseDataVO> allHeadParam = headCaseDataVO.getChildren();
                entryConstantParamReqHeadNoHost.forEach(entryParamVO -> {
                    allHeadParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                headCaseDataVO.setChildren(allHeadParam);
                newHeadData = headCaseDataVO;
            } else {
                //headDataVOList 为空，构造head
                CaseDataVO newHeadDataVO = new CaseDataVO();
                newHeadDataVO.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
                newHeadDataVO.setName("header");
                newHeadDataVO.setType("object");
                newHeadDataVO.setParamKey(EngineStringUtils.getUUIDPrefix());

                List<CaseDataVO> allHeadParam = new ArrayList<>(entryConstantParamReqHead.size());
                entryConstantParamReqHeadNoHost.forEach(entryParamVO -> {
                    allHeadParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                newHeadDataVO.setChildren(allHeadParam);
                newHeadData = newHeadDataVO;
            }
        }


        //请求入口中req_cookie，非参赛化的参数不为空，加到caseData cookie中
        CaseDataVO newCookieCaseData = null;
        if (CollectionUtils.isNotEmpty(entryConstantParamReqCookie)) {
            if (CollectionUtils.isNotEmpty(cookieDataVOList)) {
                CaseDataVO cookieCaseDataVO = cookieDataVOList.get(0);
                List<CaseDataVO> allCookieParam = cookieCaseDataVO.getChildren();
                entryConstantParamReqCookie.forEach(entryParamVO -> {
                    allCookieParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                cookieCaseDataVO.setChildren(allCookieParam);
                newCookieCaseData = cookieCaseDataVO;
            } else {
                //cookieDataVOList 为空，构造cookie
                CaseDataVO newCookieDataVO = new CaseDataVO();
                newCookieDataVO.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
                newCookieDataVO.setName("cookie");
                newCookieDataVO.setType("object");
                newCookieDataVO.setParamKey(EngineStringUtils.getUUIDPrefix());

                List<CaseDataVO> allCookieParam = new ArrayList<>(entryConstantParamReqCookie.size());
                entryConstantParamReqCookie.forEach(entryParamVO -> {
                    allCookieParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                newCookieDataVO.setChildren(allCookieParam);
                newCookieCaseData = newCookieDataVO;
            }
        }


        //请求入口中req_query，非参赛化的参数不为空，加到caseData query中
        CaseDataVO newQueryData = null;
        if (CollectionUtils.isNotEmpty(entryConstantParamReqQuery)) {
            if (CollectionUtils.isNotEmpty(queryDataVOList)) {
                CaseDataVO queryCaseDataVO = queryDataVOList.get(0);
                List<CaseDataVO> allQueryParam = queryCaseDataVO.getChildren();
                entryConstantParamReqQuery.forEach(entryParamVO -> {
                    allQueryParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                queryCaseDataVO.setChildren(allQueryParam);
                newQueryData = queryCaseDataVO;
            } else {
                //queryDataVOList 为空，构造query
                CaseDataVO newQueryDataVO = new CaseDataVO();
                newQueryDataVO.setFromType(PassValueFromTypeEnum.REQ_PARAM.getCode());
                newQueryDataVO.setName("query");
                newQueryDataVO.setType("object");
                newQueryDataVO.setParamKey(EngineStringUtils.getUUIDPrefix());

                List<CaseDataVO> allQueryParam = new ArrayList<>(entryConstantParamReqQuery.size());
                entryConstantParamReqQuery.forEach(entryParamVO -> {
                    allQueryParam.add(this.buildEntryConstantParam(metaDTO.getCaseId(), metaDTO.getEnv(), entryParamVO));
                });
                newQueryDataVO.setChildren(allQueryParam);
                newQueryData = newQueryDataVO;
            }
        }

        //重新组装请求参数caseData
        List<CaseDataVO> finalReqCaseDataVOList = new ArrayList<>(8);
        //处理header
        if (CollectionUtils.isNotEmpty(headDataVOList)) {
            finalReqCaseDataVOList.add(newHeadData == null ? headDataVOList.get(0) : newHeadData);
        } else {
            if (newHeadData != null) {
                finalReqCaseDataVOList.add(newHeadData);
            }
        }
        //处理cookie
        if (CollectionUtils.isNotEmpty(cookieDataVOList)) {
            finalReqCaseDataVOList.add(newCookieCaseData == null ? cookieDataVOList.get(0) : newCookieCaseData);
        } else {
            if (newCookieCaseData != null) {
                finalReqCaseDataVOList.add(newCookieCaseData);
            }
        }
        //处理path
        if (CollectionUtils.isNotEmpty(pathDataVOList)) {
            finalReqCaseDataVOList.add(pathDataVOList.get(0));
        }
        //处理query
        if (CollectionUtils.isNotEmpty(queryDataVOList)) {
            finalReqCaseDataVOList.add(newQueryData == null ? queryDataVOList.get(0) : newQueryData);
        } else {
            if (newQueryData != null) {
                finalReqCaseDataVOList.add(newQueryData);
            }
        }
        //处理body
        if (CollectionUtils.isNotEmpty(bodyDataVOList)) {
            finalReqCaseDataVOList.add(bodyDataVOList.get(0));
        }
        //数组中，paramKey会重复，使用{paramKey}_{paramSeq}作为时间戳
        //keyActualValueMap 里记录所有的的caseDate里的实际值
        Map<String, Object> keyActualValueMap = new HashMap<>(128);
        actualParamList.forEach(actualParam -> {
            if (actualParam.getActualValue() != null) {
                String key = actualParam.getParamSeq() == null ? actualParam.getParamKey() : actualParam.getParamKey() + "_" + actualParam.getParamSeq();
                keyActualValueMap.put(key, actualParam.getActualValue());
            }
        });
        //根据key，找到实际值，保存数据格式：List<CaseDataWithActualVO>
        String json1 = JSON.toJSONString(finalReqCaseDataVOList);
        List<CaseDataWithActualVO> caseDataWithActualVOList = JSON.parseArray(json1, CaseDataWithActualVO.class);
        for (CaseDataWithActualVO actualVO : caseDataWithActualVOList) {
            setActualValue(actualVO, keyActualValueMap);
        }
        //保存run_log_detail
        log.info("保存请求参数实际值,caseId={},runLogId={}", metaDTO.getCaseId(), metaDTO.getRunLogId());
        RunLogDetail logDetail1 = new RunLogDetail();
        logDetail1.setRunLogId(metaDTO.getRunLogId());
        logDetail1.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
        logDetail1.setType(LogDetailTypeEnum.REQ_PARAM.getCode());
        logDetail1.setContent(JSON.toJSONString(caseDataWithActualVOList, SerializerFeature.DisableCircularReferenceDetect));
        runLogDetailService.saveContentToOss(logDetail1);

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
        caseDataVO.setCaseId(caseId);
        caseDataVO.setEnv(env);
        caseDataVO.setName(entryParamVO.getName());
        caseDataVO.setParamKey(entryParamVO.getParamKey());
        caseDataVO.setType("string");
        caseDataVO.setRequired(true);
        caseDataVO.setValueType(ValueTypeEnum.CONSTANT.getCode());
        caseDataVO.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
        caseDataVO.setParamValue(entryParamVO.getValue());
        caseDataVO.setDefaultValue(entryParamVO.getValue());
        return caseDataVO;
    }

    @Override
    protected void saveResult(ExecuteMetaDTO metaDTO) {
        //1.保存执行步骤case_run_step
        CaseRunStep runStep = new CaseRunStep();
        runStep.setRunLogId(metaDTO.getRunLogId());
        runStep.setType(RunStepEnum.BUILD_CASE.getCode());
        Long[] runTime = this.getRunTime();
        runStep.setRunStart(runTime[0]);
        runStep.setRunEnd(runTime[1]);
        runStep.setRunDuration(runTime[1] - runTime[0]);
        runStep.setRunStatus(RunStatusEnum.SUCCESS.getCode());
        runStep.setRunResult(SUCCESS_CN);
        if (this.getException() != null) {
            runStep.setRunStatus(RunStatusEnum.FAILED.getCode());
            runStep.setRunResult(this.getException().getMessage());
        }
        log.info("保存用例编译步骤信息,caseId={},runLogId={}", metaDTO.getCaseId(), metaDTO.getRunLogId());
        caseRunStepService.save(runStep);

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        handleFactory.register(RunStepEnum.BUILD_CASE, this);
    }

    @Override
    protected Integer getHandleType() {
        return RunStepEnum.BUILD_CASE.getCode();
    }
}
