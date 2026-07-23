package cn.caijiajia.htestengine.utils;

import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.dto.api.NestedParameter;
import cn.caijiajia.htestauto.dto.api.SchemaInfo;
import cn.caijiajia.htestauto.dto.api.def.ApiResp;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/4/7
 */
public class ApiParamUtils {

    private static final Logger log = LoggerFactory.getLogger(ApiParamUtils.class);

    /** 接口实际response body和接口定义，映射为需要的数据格式
     * @param respText 接口响应
     * @param schemaInfo apicenter中接口response定义
     * */
    public static List<ApiCaseRespActualParam> buildApiResp(Long caseId, String env, String respText, SchemaInfo schemaInfo) {
        if (StringUtils.isEmpty(respText) || schemaInfo == null) {
            return Collections.emptyList();
        }
        List<ApiCaseRespActualParam> result = new ArrayList<>(32);
        try {
            JSONObject jsonObject;
            if ("array".equals(schemaInfo.getType())) {
                //接口返回就是array，取第一条
                JSONArray jsonArray = JSON.parseArray(respText);
                Object obj = jsonArray.get(0);
                if (obj instanceof JSONObject) {
                    jsonObject = (JSONObject) obj;
                } else {
                    //为基本类型，例如返回格式: [1, 2, 3]
                    setApiRespParamForBaseArray(caseId, env, schemaInfo.getParameters().get(0), result, obj);
                    return result.stream()
                            .filter(respActualParam -> StringUtils.isNotEmpty(respActualParam.getParamKey()))
                            .collect(Collectors.toList());
                }
            } else {
                try {
                    jsonObject = JSON.parseObject(respText);
                } catch (JSONException e) {
                    //respText不是json格式，而是基本类型
                    ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                            .caseId(caseId)
                            .env(env)
                            .paramKey(schemaInfo.getKey())
                            .paramName(schemaInfo.getName())
                            .actualValue(respText)
                            .build();
                    return ImmutableList.of(respActualParam);
                }

            }
            for (NestedParameter parameter : schemaInfo.getParameters()) {
                setApiRespParam(caseId, env, parameter, result, jsonObject);
            }
            return result.stream()
                    .filter(respActualParam -> StringUtils.isNotEmpty(respActualParam.getParamKey()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("接口实际响应body格式化出错: ", e);
            throw new HTestEngineException("接口实际响应body格式化出错");
        }
    }

    /** 接口实际response body和接口定义，映射为需要的数据格式
     * @param respText 接口响应
     * @param apiResp apicenter中接口response定义
     * */
    public static List<ApiCaseRespActualParam> buildApiRespV2(Long caseId, String env, String respText, ApiResp apiResp) {
        if (StringUtils.isEmpty(respText) || apiResp == null || CollectionUtils.isEmpty(apiResp.getChildren())) {
            return Collections.emptyList();
        }
        if("{}".equals(respText)||"[]".equals(respText)){
            return Collections.emptyList();
        }
        List<CaseDataVO> respDataVOList = apiResp.getChildren();
        CaseDataVO respDataVO = respDataVOList.get(0);
        List<ApiCaseRespActualParam> result = new ArrayList<>(32);
        try {
            JSONObject jsonObject;
            if ("array".equals(respDataVO.getType())) {
                //接口返回就是array，取第一条
                //一般入口处出错为响应失败得到一个obj，原响应为对象array
                JSONArray jsonArray=null;
                try{
                   jsonArray = JSON.parseArray(respText);
                }catch (Exception e){
                    throw new HTestEngineException("应答报文响应结构和接口定义中的应答参数结构不一致："+e.getMessage());
                }

                if(jsonArray==null||jsonArray.size()==0){
                    return Collections.emptyList();
                }
                Object obj = jsonArray.get(0);
                if (obj instanceof JSONObject) {
                    jsonObject = (JSONObject) obj;
                } else {
                    //为基本类型，例如返回格式: [1, 2, 3]
                    setApiRespParamForBaseArrayV2(caseId, env, respDataVO.getChildren().get(0), result, obj);
                    return result.stream()
                            .filter(respActualParam -> StringUtils.isNotEmpty(respActualParam.getParamKey()))
                            .collect(Collectors.toList());
                }
            } else {
                try {
                    //如果是Object，则正常转化
                    jsonObject = JSON.parseObject(respText);
                    if(jsonObject==null||jsonObject.size()==0){
                        return Collections.emptyList();
                    }
                } catch (JSONException e) {
                    //respText不是json格式，而是基本类型 、泛型
                    List<CaseDataVO> rootChildren = respDataVO.getChildren();
                    CaseDataVO root = rootChildren.get(0);
                    ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                            .caseId(caseId)
                            .env(env)
                            .paramKey(root.getParamKey())
                            .paramName(root.getName())
                            .actualValue(respText)
                            .build();
                    return ImmutableList.of(respActualParam);
                }

            }
            for (CaseDataVO child : respDataVO.getChildren()) {
                setApiRespParamV2(caseId, env, child, result, jsonObject);
            }
            return result.stream()
                    .filter(respActualParam -> StringUtils.isNotEmpty(respActualParam.getParamKey()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("接口实际响应body格式化出错: ", e);
            throw new HTestEngineException("【解析接口实际响应的body时出错】："+e.getMessage());
        }
    }

    public static List<ApiCaseRespActualParam> buildApiRespV2_fanxing(Long caseId, String env, String respText, ApiResp apiResp){
        if (StringUtils.isEmpty(respText) || apiResp == null || CollectionUtils.isEmpty(apiResp.getChildren())) {
            return Collections.emptyList();
        }
        if("{}".equals(respText)||"[]".equals(respText)){
            return Collections.emptyList();
        }
        //[
        //                {
        //                    "children": [
        //                        {
        //                            "fromType": 8,
        //                            "isItems": false,
        //                            "isRoot": false,
        //                            "name": "data",
        //                            "paramKey": "c8a6fbfb",
        //                            "required": false,
        //                            "type": "object"
        //                        }
        //                    ],
        //                    "isItems": false,
        //                    "isRoot": false,
        //                    "name": "body",
        //                    "paramKey": "0ef3c2ea",
        //                    "type": "object"
        //              }
        //          ]
        List<CaseDataVO> respDataVOList = apiResp.getChildren();
        //body所在的children列表
        CaseDataVO respDataVO = respDataVOList.get(0);
        List<ApiCaseRespActualParam> result = new ArrayList<>(32);
        try {
            JSONObject jsonObject;
            if ("array".equals(respDataVO.getType())) {
                //接口返回就是array，取第一条
                //一般入口处出错为响应失败得到一个obj，原响应为对象array
                JSONArray jsonArray=null;
                try{
                    jsonArray = JSON.parseArray(respText);
                }catch (Exception e){
                    throw new HTestEngineException("应答报文响应结构和接口定义中的应答参数结构不一致："+e.getMessage());
                }

                if(jsonArray==null||jsonArray.size()==0){
                    return Collections.emptyList();
                }
                //jsonArray.get(0)：只记录列表的第一个item值保存到redis中
                Object obj = jsonArray.get(0);
                if (obj instanceof JSONObject) {
                    jsonObject = (JSONObject) obj;
                } else {
                    //为基本类型，例如返回格式: [1, 2, 3]
                    setApiRespParamForBaseArrayV2(caseId, env, respDataVO.getChildren().get(0), result, obj);
                    return result.stream()
                            .filter(respActualParam -> StringUtils.isNotEmpty(respActualParam.getParamKey()))
                            .collect(Collectors.toList());
                }
            } else if("object".equals(respDataVO.getType())){

                try{
                    //如果是Object，则正常转化，否则为泛型 {}、[]、基本类型
                    jsonObject = JSON.parseObject(respText);
                    if(jsonObject==null||jsonObject.size()==0){
                        return Collections.emptyList();
                    }
                }catch (Exception e){
                    //-----start 泛型----
                    //泛型--数组
                    JSONArray jsonArray=null;
                    try{
                        jsonArray = JSON.parseArray(respText);
                        if(jsonArray==null||jsonArray.size()==0){
                            return Collections.emptyList();
                        }
                        List<CaseDataVO> rootChildren = respDataVO.getChildren();
                        CaseDataVO root = rootChildren.get(0);
                        ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                                .caseId(caseId)
                                .env(env)
                                .paramKey(root.getParamKey())
                                .paramName(root.getName())
                                .actualValue(respText)
                                .build();
                        return ImmutableList.of(respActualParam);

                       /* Object obj = jsonArray.get(0);
                        if (obj instanceof JSONObject) {
                            jsonObject = (JSONObject) obj;
                        } else {
                            //为基本类型，例如返回格式: [1, 2, 3]
                            setApiRespParamForBaseArrayV2(caseId, env, respDataVO.getChildren().get(0), result, obj);
                            return result.stream()
                                    .filter(respActualParam -> StringUtils.isNotEmpty(respActualParam.getParamKey()))
                                    .collect(Collectors.toList());
                        }*/
                    }catch (Exception e1){
                        //泛型--基本类型
                        //respText不是json格式，而是基本类型
                        List<CaseDataVO> rootChildren = respDataVO.getChildren();
                        CaseDataVO root = rootChildren.get(0);
                        ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                                .caseId(caseId)
                                .env(env)
                                .paramKey(root.getParamKey())
                                .paramName(root.getName())
                                .actualValue(respText)
                                .build();
                        return ImmutableList.of(respActualParam);
                    }
                    //-----end   泛型----
                }

            }else {
                //respText不是json格式，而是基本类型
                List<CaseDataVO> rootChildren = respDataVO.getChildren();
                CaseDataVO root = rootChildren.get(0);
                ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                        .caseId(caseId)
                        .env(env)
                        .paramKey(root.getParamKey())
                        .paramName(root.getName())
                        .actualValue(respText)
                        .build();
                return ImmutableList.of(respActualParam);
            }
            for (CaseDataVO child : respDataVO.getChildren()) {
                setApiRespParamV2(caseId, env, child, result, jsonObject);
            }
            return result.stream()
                    .filter(respActualParam -> StringUtils.isNotEmpty(respActualParam.getParamKey()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("接口实际响应body格式化出错: ", e);
            throw new HTestEngineException("【解析接口实际响应的body时出错】："+e.getMessage());
        }
    }
    private static void setApiRespParam(Long caseId, String env, NestedParameter parameter, List<ApiCaseRespActualParam> list,
                                        JSONObject jsonObject) {
            ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                    .caseId(caseId)
                    .env(env)
                    .paramKey(parameter.getKey())
                    .paramName(parameter.getName())
                    .build();
            String paramType = parameter.getType();
            if (Boolean.TRUE.equals(parameter.getIsRoot()) || Boolean.TRUE.equals(parameter.getIsItems())
                    || "ITEMS".equals(parameter.getName())) {
                List<NestedParameter> children = parameter.getChildren();
                for (NestedParameter child : children) {
                    setApiRespParam(caseId, env, child, list, jsonObject);
                }
            } else {
                if ("object".equals(paramType)) {
                    if (jsonObject != null) {
                        JSONObject object = jsonObject.getJSONObject(parameter.getName());
                        List<NestedParameter> children = parameter.getChildren();
                        for (NestedParameter child : children) {
                            setApiRespParam(caseId, env, child, list, object);
                        }
                    }
                } else if ("array".equals(paramType)) {
                    if (jsonObject != null) {
                        JSONArray array = jsonObject.getJSONArray(parameter.getName());
                        respActualParam.setActualValue(array);
                        list.add(respActualParam);

                        //此处array类型，可能为基本类型，例如：List<Integer>, List<String>，若为基本类型，则不再递归子节点
                        if (array != null && !array.isEmpty()) {
                            Object object1 = array.get(0);
                            if (object1 instanceof JSONObject) {
                                List<NestedParameter> children = parameter.getChildren();
                                NestedParameter firstItem = children.get(0);
                                setApiRespParam(caseId, env, firstItem, list, (JSONObject) object1);
                            }
                        }
                    }
                } else {
                    if (jsonObject != null) {
                        Object object = jsonObject.get(parameter.getName());
                        respActualParam.setActualValue(object);
                        list.add(respActualParam);
                    }

                }
            }
    }

    private static void setApiRespParamV2(Long caseId, String env, CaseDataVO caseDataVO, List<ApiCaseRespActualParam> list,
                                        JSONObject jsonObject) {
        ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                .caseId(caseId)
                .env(env)
                .paramKey(caseDataVO.getParamKey())
                .paramName(caseDataVO.getName())
                .build();
        String paramType = caseDataVO.getType();
        if (Boolean.TRUE.equals(caseDataVO.getIsRoot()) || Boolean.TRUE.equals(caseDataVO.getIsItems())
                || "ITEMS".equals(caseDataVO.getName())) {
            List<CaseDataVO> children = caseDataVO.getChildren();
            if(children!=null){
                for (CaseDataVO child : children) {
                    setApiRespParamV2(caseId, env, child, list, jsonObject);
                }
            }

        } else {
            if ("object".equals(paramType)) {
                if (jsonObject != null) {
                    JSONObject object;
                    try {
                        object = jsonObject.getJSONObject(caseDataVO.getName());
                    }catch (Exception e){
                        Object obj = jsonObject.get(caseDataVO.getName());
                        respActualParam.setActualValue(obj);
                        list.add(respActualParam);
                        return;
//                        throw new HTestEngineException("应答参数类型定义与应答报文参数类型不一致，具体参数为："+caseDataVO.getName());
                    }
                    List<CaseDataVO> children = caseDataVO.getChildren();
                    if(children!=null){
                        for (CaseDataVO child : children) {
                            setApiRespParamV2(caseId, env, child, list, object);
                        }
                    }
                }
            } else if ("array".equals(paramType)) {
                if (jsonObject != null) {
                    JSONArray array;
                    try{
                        array = jsonObject.getJSONArray(caseDataVO.getName());
                    }catch (Exception e){
                        throw new HTestEngineException("应答参数类型定义与应答报文参数类型不一致，具体参数为："+caseDataVO.getName());

                    }
                    respActualParam.setActualValue(array);
                    list.add(respActualParam);

                    //此处array类型，可能为基本类型，例如：List<Integer>, List<String>，若为基本类型，则不再递归子节点
                    if (array != null && !array.isEmpty()) {
                        Object object1 = array.get(0);
                        if (object1 instanceof JSONObject) {
                            List<CaseDataVO> children = caseDataVO.getChildren();
                            CaseDataVO firstItem = children.get(0);
                            setApiRespParamV2(caseId, env, firstItem, list, (JSONObject) object1);
                        }
                    }
                }
            } else {
                if (jsonObject != null) {
                    Object object = jsonObject.get(caseDataVO.getName());
                    respActualParam.setActualValue(object);
                    list.add(respActualParam);
                }

            }
        }
    }

    /** 接口返回格式为array，且为基本类型，例如: [1, 2, 3] */
    private static void setApiRespParamForBaseArray(Long caseId, String env, NestedParameter parameter,
                                                    List<ApiCaseRespActualParam> list, Object object) {
        ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                .caseId(caseId)
                .env(env)
                .paramKey(parameter.getKey())
                .paramName(parameter.getName())
                .build();
        respActualParam.setActualValue(object);
        list.add(respActualParam);
    }

    private static void setApiRespParamForBaseArrayV2(Long caseId, String env, CaseDataVO caseDataVO,
                                                    List<ApiCaseRespActualParam> list, Object object) {
        ApiCaseRespActualParam respActualParam = ApiCaseRespActualParam.builder()
                .caseId(caseId)
                .env(env)
                .paramKey(caseDataVO.getParamKey())
                .paramName(caseDataVO.getName())
                .build();
        respActualParam.setActualValue(object);
        list.add(respActualParam);
    }

    public static void main(String[] args) throws Exception {
        String respTextFile = "/Users/admin/Downloads/a_download/resptext1.json";
        String schemaInfoFile = "/Users/admin/Downloads/a_download/apiResp1.json";
        String respText = FileUtils.readFileToString(new File(respTextFile), Charset.defaultCharset());
        String schemaInfo = FileUtils.readFileToString(new File(schemaInfoFile), Charset.defaultCharset());
        ApiResp apiResp = JSON.parseObject(schemaInfo, ApiResp.class);
        List<ApiCaseRespActualParam> result = buildApiRespV2_fanxing(1L, "SIT", respText, apiResp);
        String s = JSON.toJSONString(result, SerializerFeature.DisableCircularReferenceDetect);
        System.out.println(s);

    }

}
