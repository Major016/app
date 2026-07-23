package cn.caijiajia.htestauto.service;

import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.domain.CaseData;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.EntryInfoParam;
import cn.caijiajia.htestauto.dto.EntryParamVO;
import cn.caijiajia.htestauto.dto.api.*;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.api.def.ApiRequest;
import cn.caijiajia.htestauto.dto.api.def.ApiResp;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.mapper.CaseInfoMapper;
import cn.caijiajia.htestauto.utils.CaseDataUtils;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/28
 */
@Service
public class CaseApiDataService {

    @Resource
    private CaseDataService caseDataService;

    @Resource
    private CaseInfoMapper caseInfoMapper;

    @Resource
    private EntryInfoParamService entryInfoParamService;

    @Resource
    private TestEntityService testEntityService;

    /** 获取接口用例的参数数据（请求参数），查询的是接口详情 */
    public List<CaseDataVO> getApiCaseDataV1(Long caseId, String env) {
        List<CaseDataVO> result = new ArrayList<>();
        CaseInfoDO caseInfoDO = caseInfoMapper.getById(caseId);
        List<CaseData> caseDataList = caseDataService.getByCaseId(caseId, env);
        //获取caseData表的所有值Map,key去重
        Map<String, CaseData> paramKeyMap = caseDataList.stream()
                .filter(caseData -> StringUtils.isNotEmpty(caseData.getParamKey()))
                .collect(Collectors.toMap(CaseData::getParamKey, Function.identity(), (i, j) -> i));
        //parentKey对应的caseData列表  【使得item删除后不可以见】
        Map<String, List<CaseData>> parentKeyAndCaseDataMap = caseDataList.stream()
                .filter(caseData -> StringUtils.isNotEmpty(caseData.getParentKey()))
                .collect(Collectors.groupingBy(CaseData::getParentKey));

        //parentKey为null对应的caseData列表
        Map<String, List<CaseData>> paramKeyMap2 = caseDataList.stream()
                .filter(caseData -> StringUtils.isEmpty(caseData.getParentKey()))
                .collect(Collectors.groupingBy(CaseData::getParamKey));
        if (!EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
            return Collections.emptyList();
        }
        //测试对象为接口
        ApiDefinition apiDefinition = testEntityService.convertToApiDefinition(caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion());
        //填充head
        //case_data中来源于请求入口的参数
        List<CaseData> caseDataFromEntry = caseDataService.getByCaseIdAndSource(caseId, env, CaseDataSourceEnum.ENTRY);
        List<CaseData> entryReqHeadParams = caseDataFromEntry.stream()
                .filter(caseData -> EntryParamTypeEnum.REQ_HEADER.getName().equals(caseData.getParamIn()))
                .collect(Collectors.toList());
        Set<String> entryReqHeadParamKeySet = entryReqHeadParams.stream().map(CaseData::getParamKey).collect(Collectors.toSet());

        List<CaseData> entryCookieHeadParams = caseDataFromEntry.stream()
                .filter(caseData -> EntryParamTypeEnum.REQ_COOKIE.getName().equals(caseData.getParamIn()))
                .collect(Collectors.toList());
        Set<String> entryCookieHeadParamKeySet = entryCookieHeadParams.stream().map(CaseData::getParamKey).collect(Collectors.toSet());

        List<CaseData> entryReqQueryParams = caseDataFromEntry.stream()
                .filter(caseData -> EntryParamTypeEnum.REQ_QUERY.getName().equals(caseData.getParamIn()))
                .collect(Collectors.toList());
        Set<String> entryReqQueryParamKeySet = entryReqQueryParams.stream().map(CaseData::getParamKey).collect(Collectors.toSet());


        //入口中，可参数化，参数类型=req类型，【并且参数值为空--更新为不为空】
        List<EntryInfoParam> emptyEntryParams = entryInfoParamService.getReqParameterizedEmptyValue(caseInfoDO.getEntryId());

        //入口中，可参数化的，类型=req_header，并且value为空
        List<EntryInfoParam> emptyEntryParamsReqHead = emptyEntryParams.stream()
                .filter(entryInfoParam -> EntryParamTypeEnum.REQ_HEADER.getName().equals(entryInfoParam.getType()))
                .collect(Collectors.toList());
        List<CaseData> caseDataFromEntryReqHeadEmptyValue = entryInfoParamService.buildCaseData(caseId, env, emptyEntryParamsReqHead);
        // 参数化的，entry_info_param的和caseData合并到一起，去重
        if (CollectionUtils.isNotEmpty(caseDataFromEntryReqHeadEmptyValue)) {
            caseDataFromEntryReqHeadEmptyValue.forEach(caseData -> {
                if (!entryReqHeadParamKeySet.contains(caseData.getParamKey())) {
                    entryReqHeadParams.add(caseData);
                }
            });
        }

        //入口中，可参数化的，类型=req_cookie，并且value为空
        List<EntryInfoParam> emptyEntryParamsReqCookie = emptyEntryParams.stream()
                .filter(entryInfoParam -> EntryParamTypeEnum.REQ_COOKIE.getName().equals(entryInfoParam.getType()))
                .collect(Collectors.toList());
        List<CaseData> caseDataFromEntryReqCookieEmptyValue = entryInfoParamService.buildCaseData(caseId, env, emptyEntryParamsReqCookie);
        // 参数化的，值为空的，合并到值不为空的一起
        if (CollectionUtils.isNotEmpty(caseDataFromEntryReqCookieEmptyValue)) {
            caseDataFromEntryReqCookieEmptyValue.forEach(caseData -> {
                if (!entryCookieHeadParamKeySet.contains(caseData.getParamKey())) {
                    entryCookieHeadParams.add(caseData);
                }
            });

        }

        //入口中，可参数化的，类型=req_query，并且value为空
        List<EntryInfoParam> emptyEntryParamsReqQuery = emptyEntryParams.stream()
                .filter(entryInfoParam -> EntryParamTypeEnum.REQ_QUERY.getName().equals(entryInfoParam.getType()))
                .collect(Collectors.toList());
        List<CaseData> caseDataFromEntryReqQueryEmptyValue = entryInfoParamService.buildCaseData(caseId, env, emptyEntryParamsReqQuery);
        // 参数化的，值为空的，合并到值不为空的一起
        if (CollectionUtils.isNotEmpty(caseDataFromEntryReqQueryEmptyValue)) {
            caseDataFromEntryReqQueryEmptyValue.forEach(caseData -> {
                if (!entryReqQueryParamKeySet.contains(caseData.getParamKey())) {
                    entryReqQueryParams.add(caseData);
                }
            });
        }

        Map<String, String> entryParamKeyAndName = entryInfoParamService.getAllParamKeyAndName(caseInfoDO.getEntryId());


        ApiRequest apiRequest = apiDefinition.getRequest();
        List<CaseDataVO> dataChildren = apiRequest.getChildren();

        CaseDataVO headCaseData = null;
        CaseDataVO cookieCaseData = null;
        CaseDataVO pathCaseData = null;
        CaseDataVO queryCaseData = null;
        CaseDataVO bodyCaseData = null;
        List<CaseDataVO> headDataList = dataChildren.stream().filter(caseDataVO -> "header".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(headDataList)) {
            headCaseData = headDataList.get(0);
        }
        List<CaseDataVO> cookieDataList = dataChildren.stream().filter(caseDataVO -> "cookie".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(cookieDataList)) {
            cookieCaseData = cookieDataList.get(0);
        }
        List<CaseDataVO> pathDataList = dataChildren.stream().filter(caseDataVO -> "path".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(pathDataList)) {
            pathCaseData = pathDataList.get(0);
        }
        List<CaseDataVO> queryDataList = dataChildren.stream().filter(caseDataVO -> "query".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(queryDataList)) {
            queryCaseData = queryDataList.get(0);
        }
        List<CaseDataVO> bodyDataList = dataChildren.stream().filter(caseDataVO -> "body".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(bodyDataList)) {
            bodyCaseData = bodyDataList.get(0);
        }

        CaseDataVO headDataVO = CaseDataUtils.buildCommonReqParamV2(apiDefinition.getApiId(), caseId, env,"header",
                paramKeyMap, headCaseData,PassValueFromTypeEnum.REQ_HEAD, entryReqHeadParams, entryParamKeyAndName);
        if (headDataVO != null) {
            result.add(headDataVO);
        }
        //填充cookie
        CaseDataVO cookieDataVO = CaseDataUtils.buildCommonReqParamV2(apiDefinition.getApiId(), caseId, env,"cookie",
                paramKeyMap, cookieCaseData,PassValueFromTypeEnum.REQ_HEAD, entryCookieHeadParams, entryParamKeyAndName);
        if (cookieDataVO != null) {
            result.add(cookieDataVO);
        }
        //填充path
        CaseDataVO pathDataVO = CaseDataUtils.buildCommonReqParamV2(apiDefinition.getApiId(), caseId, env, "path",
                paramKeyMap, pathCaseData,PassValueFromTypeEnum.REQ_PATH, Collections.emptyList(), entryParamKeyAndName);
        if (pathDataVO != null) {
            result.add(pathDataVO);
        }
        //填充query
        CaseDataVO queryDataVO = CaseDataUtils.buildCommonReqParamV2(apiDefinition.getApiId(),caseId, env, "query",
                paramKeyMap, queryCaseData,PassValueFromTypeEnum.REQ_PARAM, entryReqQueryParams, entryParamKeyAndName);
        if (queryDataVO != null) {
            result.add(queryDataVO);
        }
//        //填充request body
//        ReqBody reqBody = apiInfo.getReqBody();
//        if (reqBody != null && reqBody.getSchema() != null) {
//            SchemaInfo schemaInfo = reqBody.getSchema();
//            if (CollectionUtils.isNotEmpty(schemaInfo.getParameters())) {
//                CaseDataVO bodyData = new CaseDataVO();
//                bodyData.setCaseId(caseId);
//                bodyData.setParamKey(HTestAutoUtils.getUUIDPrefix());
//                bodyData.setName("body");
//                bodyData.setFromType(PassValueFromTypeEnum.REQ_BODY.getCode());
//                bodyData.setType(schemaInfo.getType());
//                List<CaseDataVO> bodyChildren = new ArrayList<>(schemaInfo.getParameters().size());
//                schemaInfo.getParameters().forEach(nestedParameter -> {
//                    if (Boolean.FALSE.equals(nestedParameter.getIsItems()) && CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
//                        CaseDataVO caseDataVO = buildCaseDataVO(caseId, env, paramKeyMap, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
//                        List<CaseDataVO> children = new ArrayList<>(nestedParameter.getChildren().size());
//                        for (NestedParameter child : nestedParameter.getChildren()) {
//                            children.addAll(buildReqBodyDataV2(caseId, env, paramKeyMap,null, child, nestedParameter.getKey(), caseDataVO.getParamSeq(), parentKeyAndCaseDataMap));
//                        }
//                        caseDataVO.setChildren(children);
//                        bodyChildren.add(caseDataVO);
//                    } else if (Boolean.TRUE.equals(nestedParameter.getIsItems())) {
//                        //请求body直接就是数组形式
//                        List<CaseData> itemDataList = paramKeyMap2.get(nestedParameter.getKey());
//                        List<CaseData> sortItemDataList = itemDataList.stream().sorted(Comparator.comparing(CaseData::getParamSeq)).collect(Collectors.toList());
//                        if (!"object".equals(nestedParameter.getType())) {
//                            //为基本类型
//                            sortItemDataList.forEach(itemData ->
//                                bodyChildren.add(buildCaseDataV2(caseId, env, paramKeyMap, itemData, nestedParameter, PassValueFromTypeEnum.REQ_BODY))
//                            );
//                        } else {
//                            //为object
//                            for (CaseData itemData : sortItemDataList) {
//                                CaseDataVO itemDataVO = buildCaseDataV2(caseId, env, paramKeyMap, itemData, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
//                                List<CaseDataVO> children = new ArrayList<>();
//                                for (NestedParameter child : nestedParameter.getChildren()) {
//                                    List<CaseDataVO> childDataList = buildReqBodyDataV2(caseId, env, paramKeyMap,itemData, child, nestedParameter.getKey(), itemData.getParamSeq(), parentKeyAndCaseDataMap);
//                                    children.addAll(childDataList);
//                                }
//                                itemDataVO.setChildren(children.stream().distinct().collect(Collectors.toList()));
//                                bodyChildren.add(itemDataVO);
//                            }
//                        }
//                    } else {
//                        bodyChildren.add(buildCaseDataVO(caseId, env, paramKeyMap, nestedParameter, PassValueFromTypeEnum.REQ_BODY));
//                    }
//                });
//                bodyData.setChildren(bodyChildren);
//                result.add(bodyData);
//            }
//        }
        //根据apiDef构建bodyCaseData
        List<CaseDataVO> bodyChildren = new ArrayList<>(64);
        if (bodyCaseData != null && CollectionUtils.isNotEmpty(bodyCaseData.getChildren())) {
            //获取当前时间戳
            Calendar calendar = Calendar.getInstance();
            long timestamp = calendar.getTimeInMillis();
            for (CaseDataVO caseDataVO : bodyCaseData.getChildren()) {
                if (Boolean.FALSE.equals(caseDataVO.getIsItems()) && CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    CaseDataVO caseDataVO1 = CaseDataUtils.setCaseDataV2(caseId, env, paramKeyMap.get(caseDataVO.getParamKey()), caseDataVO, PassValueFromTypeEnum.REQ_BODY);
                    List<CaseDataVO> children = new ArrayList<>(caseDataVO.getChildren().size());
                    for (CaseDataVO child : caseDataVO.getChildren()) {
                        //如果是新增整个array 的item,最上层
                        //time为父节点的时间
                        if((Boolean.TRUE.equals(child.getIsItems()))){
                            String parentKey2 = caseDataVO.getParamSeq() == null ? caseDataVO.getParamKey() : caseDataVO.getParamKey() + "_" + caseDataVO.getParamSeq();
                            List<CaseData> subCaseDataList = parentKeyAndCaseDataMap.getOrDefault(parentKey2, Collections.emptyList());
                            //如果item全都新增，则手动设置时间time
                            if (CollectionUtils.isEmpty(subCaseDataList)) {
                                CaseData caseData=new CaseData();
                                caseData.setParamSeq(timestamp);
                                caseData.setParentKey(caseDataVO.getParamKey());
                                children.addAll(buildReqBodyDataV3(caseId, env, paramKeyMap,caseData, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndCaseDataMap));
                            }else {
                                children.addAll(buildReqBodyDataV3(caseId, env, paramKeyMap,null, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndCaseDataMap));
                            }
                        }else{
                            children.addAll(buildReqBodyDataV3(caseId, env, paramKeyMap,null, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndCaseDataMap));
                        }

//                        children.addAll(buildReqBodyDataV3(caseId, env, paramKeyMap,null, child, caseDataVO.getParamKey(), caseDataVO.getParamSeq(), parentKeyAndCaseDataMap));
                    }
                    caseDataVO1.setChildren(children);
                    bodyChildren.add(caseDataVO1);
                } else if (Boolean.TRUE.equals(caseDataVO.getIsItems())) {
                    //请求body直接就是数组形式
                    List<CaseData> itemDataList = paramKeyMap2.get(caseDataVO.getParamKey());
                    //如果是新增的item,则有api定义,无caseDate数据
                    if(CollectionUtils.isEmpty(itemDataList)){
                        if(!"object".equals(caseDataVO.getType())){
                            //为基本类型，则只保存item自己的一条
                            CaseDataVO itemDataVO = buildCaseDataFromApi(caseId, env, caseDataVO, PassValueFromTypeEnum.REQ_BODY, null,timestamp);
                            bodyChildren.add(itemDataVO);
                        }else {
                            //为object
                            CaseDataVO itemDataVO = buildCaseDataFromApi(caseId, env, caseDataVO, PassValueFromTypeEnum.REQ_BODY, null,timestamp);
                            List<CaseDataVO> children = new ArrayList<>();
                            for (CaseDataVO child : caseDataVO.getChildren()) {
                                List<CaseDataVO> childDataList = buildReqBodyDataV3(caseId, env, paramKeyMap,null, child, caseDataVO.getParamKey(),timestamp , parentKeyAndCaseDataMap);
                                children.addAll(childDataList);
                            }
                            itemDataVO.setChildren(children.stream().distinct().collect(Collectors.toList()));
                            bodyChildren.add(itemDataVO);
                        }
                        continue;
                    }
                    List<CaseData> sortItemDataList = itemDataList.stream().sorted(Comparator.comparing(CaseData::getParamSeq)).collect(Collectors.toList());
                    if (!"object".equals(caseDataVO.getType())) {
                        //为基本类型
                        sortItemDataList.forEach(itemData ->
                                bodyChildren.add(buildCaseDataV2(caseId, env, paramKeyMap, itemData, caseDataVO, PassValueFromTypeEnum.REQ_BODY))
                        );
                    } else {
                        //为object
                        for (CaseData itemData : sortItemDataList) {
                            CaseDataVO itemDataVO = buildCaseDataV2(caseId, env, paramKeyMap, itemData, caseDataVO, PassValueFromTypeEnum.REQ_BODY);
                            List<CaseDataVO> children = new ArrayList<>();
                            for (CaseDataVO child : caseDataVO.getChildren()) {
                                List<CaseDataVO> childDataList = buildReqBodyDataV3(caseId, env, paramKeyMap,itemData, child, caseDataVO.getParamKey(), itemData.getParamSeq(), parentKeyAndCaseDataMap);
                                children.addAll(childDataList);
                            }
                            itemDataVO.setChildren(children.stream().distinct().collect(Collectors.toList()));
                            bodyChildren.add(itemDataVO);
                        }
                    }
                } else {
                    bodyChildren.add(CaseDataUtils.setCaseDataV2(caseId, env, paramKeyMap.get(caseDataVO.getParamKey()), caseDataVO, PassValueFromTypeEnum.REQ_BODY));
                }
            }
            bodyCaseData.setChildren(bodyChildren);
            bodyCaseData.setCaseId(caseId);
            bodyCaseData.setEnv(env);
            //body里需要设置ParamValue
            CaseDataVO bodyCaseDataVo = CaseDataUtils.setCaseDataV2(caseId, env, paramKeyMap.get(bodyCaseData.getParamKey()), bodyCaseData, PassValueFromTypeEnum.REQ_BODY);
            result.add(bodyCaseDataVo);
//            result.add(bodyCaseData);
        }
        return result;
    }

    /** 获取api resp参数
     * @param caseId 用例ID
     * */
    public List<CaseDataVO> getApiRespData(Long caseId) {
        CaseInfoDO caseInfoDO = caseInfoMapper.getById(caseId);
        if (!EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
            return Collections.emptyList();
        }
        ApiDefinition apiDefinition = testEntityService.convertToApiDefinition(caseInfoDO.getEntityId(),caseInfoDO.getEntityVersion());
        List<ApiResp> apiRespList = apiDefinition.getResponse();

        List<CaseDataVO> result = new ArrayList<>(4);

        //httpCode
        CaseDataVO codeData = new CaseDataVO();
        codeData.setCaseId(caseId);
        codeData.setEnv(EnvEnum.SIT.name());
        codeData.setFromType(PassValueFromTypeEnum.REP_CODE.getCode());
        codeData.setName("httpCode");
        //对服务端没用，只是为了前端展示
        codeData.setParamKey("httpCode");
        codeData.setType("int");
        result.add(codeData);

        List<EntryParamVO> entryRespHeadParams = entryInfoParamService.getRespHeaderParams(caseInfoDO.getEntryId());
        List<CaseDataVO> entryRespHeadCaseDataList = new ArrayList<>(entryRespHeadParams.size());
        entryRespHeadParams.forEach(entryParamVO -> {
            CaseDataVO caseDataVO = new CaseDataVO();
            caseDataVO.setCaseId(caseInfoDO.getId());
            caseDataVO.setParamKey(entryParamVO.getParamKey());
            caseDataVO.setValueType(ValueTypeEnum.CONSTANT.getCode());
            caseDataVO.setEnv(EnvEnum.SIT.name());
            caseDataVO.setName(entryParamVO.getName());
            caseDataVO.setType("string");
            caseDataVO.setRequired(Boolean.TRUE);
            caseDataVO.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
            entryRespHeadCaseDataList.add(caseDataVO);
        });
        CaseDataVO headData = null;
        ApiResp firstResponse = apiRespList.get(0);
        List<CaseDataVO> children = firstResponse.getChildren();
        if (CollectionUtils.isNotEmpty(children)) {
            List<CaseDataVO> headDataList = children.stream().filter(caseDataVO -> "header".equals(caseDataVO.getName())).collect(Collectors.toList());
            headData = CollectionUtils.isEmpty(headDataList) ? null : headDataList.get(0);
        }
        if (headData != null && CollectionUtils.isNotEmpty(headData.getChildren())) {
            entryRespHeadCaseDataList.addAll(headData.getChildren());
            headData.setChildren(entryRespHeadCaseDataList);
        } else if (CollectionUtils.isNotEmpty(entryRespHeadCaseDataList)) {
            //接口定义中不存在header, 同时入口中存在header
            CaseDataVO headData2 = new CaseDataVO();
            headData2.setCaseId(caseId);
            headData2.setParamKey(EncryptUtils.geneMd5(apiDefinition.getApiId() + "/response/" + firstResponse.getCode() + "/header"));
            headData2.setName("header");
            headData2.setType("object");
            headData2.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
            headData2.setChildren(entryRespHeadCaseDataList);
            headData = headData2;
        }
        if (headData != null) {
            result.add(headData);
        }
        List<CaseDataVO> bodyList = children.stream().filter(caseDataVO -> "body".equals(caseDataVO.getName())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bodyList)) {
            return result;
        }
        result.add(bodyList.get(0));
        return result;
    }

    /**
     * 不用了
     * @param caseId
     * @param env
     * @param paramKeyMap
     * @param caseData
     * @param nestedParameter
     * @param parentKey
     * @param time
     * @param parentKeyMap
     * @return
     */
    private List<CaseDataVO> buildReqBodyDataV2(Long caseId, String env, Map<String, CaseData> paramKeyMap, CaseData caseData,
                                          NestedParameter nestedParameter, String parentKey, Long time,
                                          Map<String, List<CaseData>> parentKeyMap) {
        String parentKey2 = time == null ? parentKey : parentKey + "_" + time;
        List<CaseData> subCaseDataList = parentKeyMap.getOrDefault(parentKey2, Collections.emptyList());
        List<CaseData> sortSubCaseDataList = subCaseDataList.stream().sorted(Comparator.comparing(CaseData::getParamSeq)).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(sortSubCaseDataList)) {
            List<CaseDataVO> dataVOList = new ArrayList<>();
            for (CaseData data : sortSubCaseDataList) {
                if (!nestedParameter.getKey().equals(data.getParamKey())) {
                    continue;
                }
                CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, data, nestedParameter, PassValueFromTypeEnum.REQ_BODY);

                if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
                    List<CaseDataVO> caseDataVOList = new ArrayList<>(nestedParameter.getChildren().size());
                    for (NestedParameter nestedParameter1 : nestedParameter.getChildren()) {
                        List<CaseData> dataList = parentKeyMap.get(parentKey2);
                        CaseData targetData = dataList.stream().filter(caseData1 -> nestedParameter.getKey().equals(caseData1.getParamKey())).collect(Collectors.toList()).get(0);

                        List<CaseDataVO> subCaseDataVO = buildReqBodyDataV2(caseId, env, paramKeyMap, targetData, nestedParameter1,
                                nestedParameter.getKey(), data.getParamSeq(), parentKeyMap);
                        caseDataVOList.addAll(subCaseDataVO);
                    }
                    curDataVO.setChildren(caseDataVOList);
                    dataVOList.add(curDataVO);
                } else if (Boolean.TRUE.equals(nestedParameter.getIsItems()) && !"object".equals(nestedParameter.getType())) {
                    curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, data, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
                    dataVOList.add(curDataVO);
                } else {
                    List<CaseData> dataList = parentKeyMap.get(parentKey2);
                    CaseData targetData = dataList.stream().filter(caseData1 -> nestedParameter.getKey().equals(caseData1.getParamKey())).collect(Collectors.toList()).get(0);
                    curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, targetData, nestedParameter, PassValueFromTypeEnum.REQ_BODY);

                    return ImmutableList.of(curDataVO);
                }
            }
            return dataVOList;


        } else {
            if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
                CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, caseData, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
                List<CaseDataVO> caseDataVOList = new ArrayList<>(nestedParameter.getChildren().size());
                for (NestedParameter nestedParameter1 : nestedParameter.getChildren()) {
                    List<CaseDataVO> subCaseDataVO = buildReqBodyDataV2(caseId, env, paramKeyMap, null, nestedParameter1,
                            nestedParameter.getKey(), caseData.getParamSeq(), parentKeyMap);
                    caseDataVOList.addAll(subCaseDataVO);
                }
                curDataVO.setChildren(caseDataVOList);
                return ImmutableList.of(curDataVO);
            }
            return ImmutableList.of(buildCaseDataV2(caseId, env, paramKeyMap, caseData, nestedParameter, PassValueFromTypeEnum.REQ_BODY));
        }
    }


    /**
     *
     * @param caseId
     * @param env
     * @param paramKeyMap
     * @param caseData   caseDataVO的父节点
     * @param caseDataVO  当前节点定义
     * @param parentKey
     * @param time
     * @param parentKeyMap
     * @return
     */
    private List<CaseDataVO> buildReqBodyDataV3(Long caseId, String env, Map<String, CaseData> paramKeyMap, CaseData caseData,
                                                CaseDataVO caseDataVO, String parentKey, Long time,
                                                Map<String, List<CaseData>> parentKeyMap) {
        //time为父节点的时间
        String parentKey2 = time == null ? parentKey : parentKey + "_" + time;

        //1、首先从caseData中找数据
        List<CaseData> subCaseDataList = parentKeyMap.getOrDefault(parentKey2, Collections.emptyList());
        List<CaseData> sortSubCaseDataList = subCaseDataList.stream().sorted(Comparator.comparing(CaseData::getParamSeq)).collect(Collectors.toList());
        //2、再从api接口定义中找一下数据
        //当time ！= null 则说明父节点【list<Object> item的parentKey=parentKey】是数组的item,
        // 此时，下一层节点应该是【list<Object> 的object的属性，那么他的parentKey=parentKey_time】
        if(time!=null){
            if(CollectionUtils.isNotEmpty(sortSubCaseDataList)){
                //如果api-caseDataVO.getParamKey定义了，caseData中没有，那么肯定是接口新增了参数
                List<CaseData> findCaseData = sortSubCaseDataList.stream().filter(d -> caseDataVO.getParamKey().equals(d.getParamKey())).collect(Collectors.toList());

                if (CollectionUtils.isEmpty(findCaseData)){
                    //可能被删了
                    CaseDataVO curDataVO = buildCaseDataFromApi(caseId, env,caseDataVO, PassValueFromTypeEnum.REQ_BODY,parentKey, time);

                    if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
//                        CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REQ_BODY);
                        List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                        for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                            Long paramSeq2 = caseData == null ? null : caseData.getParamSeq();
                            //父节点 caseData
                            caseData= JavaBeanUtils.copyBean(curDataVO, CaseData.class);
                            List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, caseData, nestedParameter1,
                                    caseDataVO.getParamKey(), paramSeq2, parentKeyMap);
                            caseDataVOList.addAll(subCaseDataVO);
                        }
                        curDataVO.setChildren(caseDataVOList);
                        return ImmutableList.of(curDataVO);
                    }
//                    return ImmutableList.of(buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REQ_BODY));
                    return ImmutableList.of(curDataVO);
                }
            }else {
                //item及子节点，caseData中都没有
                CaseDataVO curDataVO = buildCaseDataFromApi(caseId, env,caseDataVO, PassValueFromTypeEnum.REQ_BODY,parentKey, time);
                if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                    for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                        Long paramSeq2 = caseData == null ? null : caseData.getParamSeq();
                        //父节点 caseData
                        caseData= JavaBeanUtils.copyBean(curDataVO, CaseData.class);
                        List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, caseData, nestedParameter1,
                                caseDataVO.getParamKey(), paramSeq2==null?time:paramSeq2, parentKeyMap);
                        caseDataVOList.addAll(subCaseDataVO);
                    }
                    curDataVO.setChildren(caseDataVOList);
                    return ImmutableList.of(curDataVO);
                }
                return ImmutableList.of(curDataVO);

            }
        }

        if (CollectionUtils.isNotEmpty(sortSubCaseDataList)) {

            List<CaseDataVO> dataVOList = new ArrayList<>();
            //先拿掉time!=null的，注释的部分删了
            for (CaseData data : sortSubCaseDataList) {
                if (!caseDataVO.getParamKey().equals(data.getParamKey())) {
                    continue;
                }
                CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, data, caseDataVO, PassValueFromTypeEnum.REQ_BODY);

                if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                    List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                    for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                        List<CaseData> dataList = parentKeyMap.get(parentKey2);
                        CaseData targetData = dataList.stream().filter(caseData1 -> caseDataVO.getParamKey().equals(caseData1.getParamKey())).collect(Collectors.toList()).get(0);

                        List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, targetData, nestedParameter1,
                                caseDataVO.getParamKey(), data.getParamSeq(), parentKeyMap);
                        caseDataVOList.addAll(subCaseDataVO);
                    }
                    curDataVO.setChildren(caseDataVOList);
                    dataVOList.add(curDataVO);
                } else if (Boolean.TRUE.equals(caseDataVO.getIsItems()) && !"object".equals(caseDataVO.getType())) {
                    curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, data, caseDataVO, PassValueFromTypeEnum.REQ_BODY);
                    dataVOList.add(curDataVO);
                } else {
                    List<CaseData> dataList = parentKeyMap.get(parentKey2);
                    CaseData targetData = dataList.stream().filter(caseData1 -> caseDataVO.getParamKey().equals(caseData1.getParamKey())).collect(Collectors.toList()).get(0);
                    curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, targetData, caseDataVO, PassValueFromTypeEnum.REQ_BODY);

                    return ImmutableList.of(curDataVO);
                }
            }
            return dataVOList;


        } else {

            //-----新增----
            //----body(obj)-下级Obj-下级item
            if(Boolean.TRUE.equals(caseDataVO.getIsItems())){
                long timestamp=System.currentTimeMillis();
                caseData=new CaseData();
                caseData.setParamSeq(timestamp);
                caseData.setParentKey(parentKey);
            }
            //-----新增-----
            if (CollectionUtils.isNotEmpty(caseDataVO.getChildren())) {
                CaseDataVO curDataVO = buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REQ_BODY);
                List<CaseDataVO> caseDataVOList = new ArrayList<>(caseDataVO.getChildren().size());
                for (CaseDataVO nestedParameter1 : caseDataVO.getChildren()) {
                    Long paramSeq2 = caseData == null ? null : caseData.getParamSeq();
                    List<CaseDataVO> subCaseDataVO = buildReqBodyDataV3(caseId, env, paramKeyMap, null, nestedParameter1,
                            caseDataVO.getParamKey(), paramSeq2, parentKeyMap);
                    caseDataVOList.addAll(subCaseDataVO);
                }
                curDataVO.setChildren(caseDataVOList);
                return ImmutableList.of(curDataVO);
            }
            return ImmutableList.of(buildCaseDataV2(caseId, env, paramKeyMap, caseData, caseDataVO, PassValueFromTypeEnum.REQ_BODY));
        }
    }

    /**
     * 特殊情况
     * @param caseId
     * @param env
     * @param fromTypeEnum
     * @return
     */
    private CaseDataVO buildCaseDataFromApi(Long caseId, String env,
                                       CaseDataVO caseDataVO, PassValueFromTypeEnum fromTypeEnum,String parentKey, Long time) {
//        CaseData caseData1 = caseData == null ? paramKeyMap.get(nestedParameter.getKey()) : caseData;
        //time为父节点的时间
        if(parentKey==null){
            return CaseDataUtils.setCaseDataFromApi(caseId, env,  caseDataVO, fromTypeEnum,parentKey,time);
        }
        String parentKey2 = time == null ? parentKey : parentKey + "_" + time;
        return CaseDataUtils.setCaseDataFromApi(caseId, env,  caseDataVO, fromTypeEnum,parentKey2,time);
    }
    //废弃
    private CaseDataVO buildCaseDataV2(Long caseId, String env, Map<String, CaseData> paramKeyMap, CaseData caseData,
                                       NestedParameter nestedParameter, PassValueFromTypeEnum fromTypeEnum) {
        CaseData caseData1 = caseData == null ? paramKeyMap.get(nestedParameter.getKey()) : caseData;
        return CaseDataUtils.setCaseDataVO(caseId, env, caseData1, nestedParameter, fromTypeEnum);
    }

    /**
     * @param caseId
     * @param env
     * @param caseData  caseDataVO的当面节点-或者在caseData表的当前节点
     * @param caseDataVO 当前节点定义
     * @param fromTypeEnum
     * @return
     */
    private CaseDataVO buildCaseDataV2(Long caseId, String env, Map<String, CaseData> paramKeyMap, CaseData caseData,
                                       CaseDataVO caseDataVO, PassValueFromTypeEnum fromTypeEnum) {
        CaseData caseData1 = caseData == null ? paramKeyMap.get(caseDataVO.getParamKey()) : caseData;
        return CaseDataUtils.setCaseDataV2(caseId, env, caseData1, caseDataVO, fromTypeEnum);
    }

    public static void main(String[] args) {
        //获取当前时间戳
        Calendar calendar = Calendar.getInstance();
        long timeInMillis = calendar.getTimeInMillis();
        System.out.println(calendar.getTimeInMillis());
        System.out.println(System.currentTimeMillis());
        //true
        System.out.println(Calendar.getInstance().getTimeInMillis()==System.currentTimeMillis());
    }

}
