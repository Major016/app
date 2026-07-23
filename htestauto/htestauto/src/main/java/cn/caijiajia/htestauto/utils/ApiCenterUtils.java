package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.dto.CaseDataVO;
import cn.caijiajia.htestauto.dto.api.*;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.api.def.ApiRequest;
import cn.caijiajia.htestauto.dto.api.def.ApiResp;
import cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.BeanUtils;

import java.io.FileInputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/28
 */
public class ApiCenterUtils {

    /** 生成参数key */
    public static void geneKey(ApiInfo apiDocInfo) {
        String apiId = apiDocInfo.getApiId();
        //1.处理req_header
        List<HeaderParameter> headerParameters = apiDocInfo.getHeaders();
        headerParameters.forEach(parameter -> parameter.setKey(geneKey(apiId + "/header", parameter)));
        apiDocInfo.setHeaders(headerParameters);

        //2.处理req_path
        List<PathParameter> pathParameters = apiDocInfo.getPaths();
        pathParameters.forEach(parameter -> parameter.setKey(geneKey(apiId + "/path", parameter)));
        apiDocInfo.setPaths(pathParameters);

        //3.处理req_query
        List<QueryParameter> queryParameters = apiDocInfo.getQuery();
        queryParameters.forEach(parameter -> parameter.setKey(geneKey(apiId + "/query", parameter)));
        apiDocInfo.setQuery(queryParameters);

        //4.处理req_body
        ReqBody reqBody = apiDocInfo.getReqBody();
        SchemaInfo schemaInfo = reqBody.getSchema();
        List<NestedParameter> nestedParameters = schemaInfo.getParameters();
        geneReqBodyKey(apiId + "/reqBody", nestedParameters);
        schemaInfo.setParameters(nestedParameters);
        reqBody.setSchema(schemaInfo);
        apiDocInfo.setReqBody(reqBody);

        //5.处理resp_body
        List<ApiResponse> apiResponses = apiDocInfo.getResponses();
        for (ApiResponse apiResponse : apiResponses) {
            SchemaInfo schemaInfo1 = apiResponse.getSchema();
            if (schemaInfo1 != null) {
                //schemaInfo需要设置key。当接口返回不是json，而是基本类型，需要key来映射实际返回值
                schemaInfo1.setKey(EncryptUtils.geneMd5(apiId + "/respSchema/" + schemaInfo1.getName()));
                List<NestedParameter> parameters = schemaInfo1.getParameters();
                geneReqBodyKey(apiId + "/respBody", parameters);
                schemaInfo1.setParameters(parameters);
                apiResponse.setSchema(schemaInfo1);
            }
        }
        apiDocInfo.setResponses(apiResponses);

    }

    /** 生成参数key
     * @param prefix 前缀，例如：query、reqBody/root
     * @param parameter 参数
     * */
    private static String geneKey(String prefix, Parameter parameter) {
        String input = prefix + "/" + parameter.getName();
        return EncryptUtils.geneMd5(input);
    }

    private static void geneReqBodyKey(String prefix, List<NestedParameter> nestedParameters) {
        for (NestedParameter nestedParameter : nestedParameters) {
            String key = geneKey(prefix, nestedParameter);
            nestedParameter.setKey(key);
            List<NestedParameter> children = nestedParameter.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                geneReqBodyKey(prefix + "/" + nestedParameter.getName(), children);
            }
            nestedParameter.setChildren(children);
        }
    }

    public static void geneReqBodyKeyV2(String prefix, List<CaseDataVO> caseDataVOList) {
        for (CaseDataVO caseDataVO : caseDataVOList) {
            String key = EncryptUtils.geneMd5(prefix + "/" + caseDataVO.getName());
            caseDataVO.setParamKey(key);
            List<CaseDataVO> children = caseDataVO.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                geneReqBodyKeyV2(prefix + "/" + caseDataVO.getName(), children);
            }
            caseDataVO.setChildren(children);
        }
    }

    /** 转换为自定义的数据结构
     * @param apiInfo apicenter定义的原始结构
     * */
    public static ApiDefinition convert(ApiInfo apiInfo) {
        String apiId = apiInfo.getApiId();
        ApiDefinition result = new ApiDefinition();
        BeanUtils.copyProperties(apiInfo, result);

        ApiRequest apiRequest = new ApiRequest();
        List<CaseDataVO> requestChildren = new ArrayList<>(8);

        List<HeaderParameter> headerParameters = apiInfo.getHeaders();
        if (CollectionUtils.isNotEmpty(headerParameters)) {
            CaseDataVO headData = new CaseDataVO();
            headData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/header"));
            headData.setName("header");
            headData.setType("object");
            headData.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
            List<CaseDataVO> headDataList = CaseDataUtils.buildSimpleCaseData(null, headerParameters, PassValueFromTypeEnum.REQ_HEAD);
            //计算参数key
            headDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/header/" + dataVO.getName())));
            headData.setChildren(headDataList);
            requestChildren.add(headData);
        }

        List<CookieParameter> cookieParameters = apiInfo.getCookies();
        if (CollectionUtils.isNotEmpty(cookieParameters)) {
            CaseDataVO cookieData = new CaseDataVO();
            cookieData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/cookie"));
            cookieData.setName("cookie");
            cookieData.setType("object");
            cookieData.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
            List<CaseDataVO> cookieDataList = CaseDataUtils.buildSimpleCaseData(null, cookieParameters, PassValueFromTypeEnum.REQ_HEAD);
            //计算参数key
            cookieDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/cookie/" + dataVO.getName())));
            cookieData.setChildren(cookieDataList);
            requestChildren.add(cookieData);
        }

        List<PathParameter> pathParameters = apiInfo.getPaths();
        if (CollectionUtils.isNotEmpty(pathParameters)) {
            CaseDataVO pathData = new CaseDataVO();
            pathData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/path"));
            pathData.setName("path");
            pathData.setType("object");
            pathData.setFromType(PassValueFromTypeEnum.REQ_PATH.getCode());
            List<CaseDataVO> pathDataList = CaseDataUtils.buildSimpleCaseData(null, pathParameters, PassValueFromTypeEnum.REQ_PATH);
            //计算参数key
            pathDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/path/" + dataVO.getName())));
            pathData.setChildren(pathDataList);
            requestChildren.add(pathData);
        }

        List<QueryParameter> queryParameters = apiInfo.getQuery();
        if (CollectionUtils.isNotEmpty(queryParameters)) {
            CaseDataVO queryData = new CaseDataVO();
            queryData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/query"));
            queryData.setName("query");
            queryData.setType("object");
            queryData.setFromType(PassValueFromTypeEnum.REQ_PARAM.getCode());
            List<CaseDataVO> queryDataList = CaseDataUtils.buildSimpleCaseData(null, queryParameters, PassValueFromTypeEnum.REQ_PARAM);
            //计算参数key
            queryDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/query/" + dataVO.getName())));
            queryData.setChildren(queryDataList);
            requestChildren.add(queryData);
        }

        ReqBody reqBody = apiInfo.getReqBody();
        if (reqBody != null && reqBody.getSchema() != null) {
            apiRequest.setMediaType(reqBody.getMediaType());

            SchemaInfo schemaInfo = reqBody.getSchema();
            if (schemaInfo != null && CollectionUtils.isNotEmpty(schemaInfo.getParameters())) {
                CaseDataVO bodyData = new CaseDataVO();
                bodyData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/body"));
                bodyData.setName("body");
                bodyData.setFromType(PassValueFromTypeEnum.REQ_BODY.getCode());
                bodyData.setType(schemaInfo.getType());
                List<CaseDataVO> bodyChildren = new ArrayList<>(schemaInfo.getParameters().size());
                schemaInfo.getParameters().forEach(nestedParameter -> {
                    if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
                        CaseDataVO caseDataVO = CaseDataUtils.buildSimpleCaseData(null, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
                        List<CaseDataVO> children = new ArrayList<>(nestedParameter.getChildren().size());
                        for (NestedParameter parameter1 : nestedParameter.getChildren()) {
                            children.add(buildReqBodyDataVO(null, parameter1));
                        }
                        caseDataVO.setChildren(children);
                        bodyChildren.add(caseDataVO);
                    } else {
                        bodyChildren.add(CaseDataUtils.buildSimpleCaseData(null, nestedParameter, PassValueFromTypeEnum.REQ_BODY));
                    }
                });
                //计算参数key
                ApiCenterUtils.geneReqBodyKeyV2(apiId + "/request/body", bodyChildren);
                bodyData.setChildren(bodyChildren);
                requestChildren.add(bodyData);
            }else if (schemaInfo != null && !"object".equals(schemaInfo.getType()) && !"array".equals(schemaInfo.getType()) && CollectionUtils.isEmpty(schemaInfo.getParameters())) {
                //reqBody直接就是基本类型，例如：字符串、整型、bool值
                CaseDataVO bodyData = new CaseDataVO();
                bodyData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/body"));
                bodyData.setName("body");
                bodyData.setFromType(PassValueFromTypeEnum.REQ_BODY.getCode());
                bodyData.setType(schemaInfo.getType());

                CaseDataVO child = new CaseDataVO();
                child.setParamKey(EncryptUtils.geneMd5(apiId + "/request/body/" + schemaInfo.getName()));
                child.setFromType(PassValueFromTypeEnum.REQ_BODY.getCode());
                child.setName(schemaInfo.getName());
                child.setType(schemaInfo.getType());
                child.setDescription(schemaInfo.getDescription());

                bodyData.setChildren(ImmutableList.of(child));
                requestChildren.add(bodyData);
            }
        }

        apiRequest.setChildren(requestChildren);
        result.setRequest(apiRequest);

        //处理response
        List<ApiResp> respList = new ArrayList<>();
        for (ApiResponse apiResponse : apiInfo.getResponses()) {
            ApiResp apiResp = new ApiResp();
            apiResp.setCode(apiResponse.getCode());
            apiResp.setRespId(apiResponse.getRespId());
            apiResp.setMediaType(apiResponse.getMediaType());
            apiResp.setMessage(apiResponse.getMessage());

            List<CaseDataVO> apiRespChildren = new ArrayList<>(4);

            SchemaInfo schemaInfo = apiResponse.getSchema();
            List<HeaderParameter> respHeadParameters = apiResponse.getHeaders();
            if (CollectionUtils.isNotEmpty(respHeadParameters)) {
                CaseDataVO headData = new CaseDataVO();
                headData.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/header"));
                headData.setName("header");
                headData.setType("object");
                headData.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
                List<CaseDataVO> headDataList = CaseDataUtils.buildSimpleCaseData(null, respHeadParameters, PassValueFromTypeEnum.REP_HEAD);
                //计算参数key
                headDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/header/" + dataVO.getName())));
                headData.setChildren(headDataList);
                apiRespChildren.add(headData);
            }

            if (schemaInfo != null && CollectionUtils.isNotEmpty(schemaInfo.getParameters())) {
                CaseDataVO bodyData = new CaseDataVO();
                bodyData.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/body"));
                bodyData.setName("body");
                bodyData.setType(schemaInfo.getType());
                List<CaseDataVO> bodyChildren = new ArrayList<>(schemaInfo.getParameters().size());
                schemaInfo.getParameters().forEach(nestedParameter -> {
                    if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
                        CaseDataVO caseDataVO = CaseDataUtils.buildSimpleCaseData(null,
                                nestedParameter, PassValueFromTypeEnum.REP_BODY);
                        List<CaseDataVO> children = new ArrayList<>(nestedParameter.getChildren().size());
                        for (NestedParameter parameter1 : nestedParameter.getChildren()) {
                            children.add(buildRespBodyDataVO(null, parameter1));
                        }
                        caseDataVO.setChildren(children);
                        bodyChildren.add(caseDataVO);
                    } else {
                        bodyChildren.add(CaseDataUtils.buildSimpleCaseData(null, nestedParameter, PassValueFromTypeEnum.REP_BODY));
                    }
                });
                //计算参数key
                ApiCenterUtils.geneReqBodyKeyV2(apiId + "/response/" + apiResponse.getCode() + "/body", bodyChildren);
                bodyData.setChildren(bodyChildren);
                apiRespChildren.add(bodyData);
            } else if (schemaInfo != null && !"object".equals(schemaInfo.getType()) && !"array".equals(schemaInfo.getType()) && CollectionUtils.isEmpty(schemaInfo.getParameters())) {
                //respBody不是json，直接就是基本类型，例如：字符串、整型、bool值
                CaseDataVO bodyData = new CaseDataVO();
                bodyData.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/body"));
                bodyData.setName("body");
                bodyData.setType(schemaInfo.getType());

                CaseDataVO child = new CaseDataVO();
                child.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/body/" + schemaInfo.getName()));
                child.setFromType(PassValueFromTypeEnum.REP_BODY.getCode());
                child.setName(schemaInfo.getName());
                child.setType(schemaInfo.getType());
                child.setDescription(schemaInfo.getDescription());

                bodyData.setChildren(ImmutableList.of(child));
                apiRespChildren.add(bodyData);
            }
            apiResp.setChildren(apiRespChildren);

            respList.add(apiResp);
        }
        result.setResponse(respList);
        return result;
    }


    private static CaseDataVO buildReqBodyDataVO(String env, NestedParameter nestedParameter) {
        if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
            CaseDataVO curDataVO = CaseDataUtils.buildSimpleCaseData(env, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
            List<CaseDataVO> caseDataVOList = new ArrayList<>(nestedParameter.getChildren().size());
            for (NestedParameter nestedParameter1 : nestedParameter.getChildren()) {
                CaseDataVO subCaseDataVO = buildReqBodyDataVO(env, nestedParameter1);
                caseDataVOList.add(subCaseDataVO);
            }
            curDataVO.setChildren(caseDataVOList);
            return curDataVO;
        }
        return CaseDataUtils.buildSimpleCaseData(env, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
    }

    private static CaseDataVO buildRespBodyDataVO(String env, NestedParameter nestedParameter) {
        if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
            CaseDataVO curDataVO = CaseDataUtils.buildSimpleCaseData(env, nestedParameter, PassValueFromTypeEnum.REP_BODY);
            List<CaseDataVO> caseDataVOList = new ArrayList<>(nestedParameter.getChildren().size());
            for (NestedParameter nestedParameter1 : nestedParameter.getChildren()) {
                CaseDataVO subCaseDataVO = buildRespBodyDataVO(env, nestedParameter1);
                caseDataVOList.add(subCaseDataVO);
            }
            curDataVO.setChildren(caseDataVOList);
            return curDataVO;
        }
        return CaseDataUtils.buildSimpleCaseData(env, nestedParameter, PassValueFromTypeEnum.REP_BODY);
    }

    public static void main(String[] args) throws Exception {
        String filepath = "/Users/admin/Downloads/api_def2.json";
        String s = IOUtils.toString(new FileInputStream(filepath), Charset.defaultCharset());
        ApiInfo apiInfo = JSON.parseObject(s, ApiInfo.class);

        ApiDefinition apiDefinition = convert(apiInfo);
        System.out.println(JSON.toJSONString(apiDefinition));
    }

    /**
     * 转换为自定义的数据结构
     * @param apiInfo apicenter定义的原始结构
     * @param flag    用于区分/apis/{apiId}:diff【请求和响应多一层children】 和/apis/{apiId} 两个接口
     * @return
     */
    public static ApiDefinition convert(ApiInfo apiInfo,Integer flag) {
        String apiId = apiInfo.getApiId();
        ApiDefinition result = new ApiDefinition();
        BeanUtils.copyProperties(apiInfo, result);

        ApiRequest apiRequest = new ApiRequest();
        List<CaseDataVO> requestChildren = new ArrayList<>(8);

        List<HeaderParameter> headerParameters = apiInfo.getHeaders();
        if (CollectionUtils.isNotEmpty(headerParameters)) {
            CaseDataVO headData = new CaseDataVO();
            headData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/header"));
            headData.setName("header");
            headData.setType("object");
            headData.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
            List<CaseDataVO> headDataList = CaseDataUtils.buildSimpleCaseData(null, headerParameters, PassValueFromTypeEnum.REQ_HEAD);
            //计算参数key
            headDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/header/" + dataVO.getName())));
            headData.setChildren(headDataList);
            requestChildren.add(headData);
        }

        List<CookieParameter> cookieParameters = apiInfo.getCookies();
        if (CollectionUtils.isNotEmpty(cookieParameters)) {
            CaseDataVO cookieData = new CaseDataVO();
            cookieData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/cookie"));
            cookieData.setName("cookie");
            cookieData.setType("object");
            cookieData.setFromType(PassValueFromTypeEnum.REQ_HEAD.getCode());
            List<CaseDataVO> cookieDataList = CaseDataUtils.buildSimpleCaseData(null, cookieParameters, PassValueFromTypeEnum.REQ_HEAD);
            //计算参数key
            cookieDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/cookie/" + dataVO.getName())));
            cookieData.setChildren(cookieDataList);
            requestChildren.add(cookieData);
        }

        List<PathParameter> pathParameters = apiInfo.getPaths();
        if (CollectionUtils.isNotEmpty(pathParameters)) {
            CaseDataVO pathData = new CaseDataVO();
            pathData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/path"));
            pathData.setName("path");
            pathData.setType("object");
            pathData.setFromType(PassValueFromTypeEnum.REQ_PATH.getCode());
            List<CaseDataVO> pathDataList = CaseDataUtils.buildSimpleCaseData(null, pathParameters, PassValueFromTypeEnum.REQ_PATH);
            //计算参数key
            pathDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/path/" + dataVO.getName())));
            pathData.setChildren(pathDataList);
            requestChildren.add(pathData);
        }

        List<QueryParameter> queryParameters = apiInfo.getQuery();
        if (CollectionUtils.isNotEmpty(queryParameters)) {
            CaseDataVO queryData = new CaseDataVO();
            queryData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/query"));
            queryData.setName("query");
            queryData.setType("object");
            queryData.setFromType(PassValueFromTypeEnum.REQ_PARAM.getCode());
            List<CaseDataVO> queryDataList = CaseDataUtils.buildSimpleCaseData(null, queryParameters, PassValueFromTypeEnum.REQ_PARAM);
            //计算参数key
            queryDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/request/query/" + dataVO.getName())));
            queryData.setChildren(queryDataList);
            requestChildren.add(queryData);
        }

        ReqBody reqBody = apiInfo.getReqBody();
        if (reqBody != null && reqBody.getSchema() != null) {
            apiRequest.setMediaType(reqBody.getMediaType());

            SchemaInfo schemaInfo = reqBody.getSchema();
            if (CollectionUtils.isNotEmpty(schemaInfo.getParameters())) {
                CaseDataVO bodyData = new CaseDataVO();
                bodyData.setParamKey(EncryptUtils.geneMd5(apiId + "/request/body"));
                bodyData.setName("body");
                bodyData.setFromType(PassValueFromTypeEnum.REQ_BODY.getCode());
                bodyData.setType(schemaInfo.getType());
//                List<CaseDataVO> bodyChildren = new ArrayList<>(schemaInfo.getParameters().size());
                List<CaseDataVO> bodyChildren = new ArrayList<>();

                //变更接口 /apis/{apiId}:diff 多了一层children
                List<NestedParameter> parameters = schemaInfo.getParameters();
                if(flag==1 && CollectionUtils.isNotEmpty(parameters)){
                    //根节点
                    bodyData.setDescription(parameters.get(0).getDescription());
                    //false
                    bodyData.setDeprecated(parameters.get(0).getDeprecated());
                    //CHG
                    bodyData.setOp(parameters.get(0).getOp());
                    bodyData.setDiffList(parameters.get(0).getDiffList());
                    parameters=parameters.get(0).getChildren();

                }
                //reqBody不是json，直接就是基本类型，例如：字符串、整型、bool值？？
                //暂时先不多考虑
                parameters=parameters!=null?parameters:new ArrayList<>();

                parameters.forEach(nestedParameter -> {
                    if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
                        CaseDataVO caseDataVO = CaseDataUtils.buildSimpleCaseData(null, nestedParameter, PassValueFromTypeEnum.REQ_BODY);
                        List<CaseDataVO> children = new ArrayList<>(nestedParameter.getChildren().size());
                        for (NestedParameter parameter1 : nestedParameter.getChildren()) {
                            children.add(buildReqBodyDataVO(null, parameter1));
                        }
                        caseDataVO.setChildren(children);
                        bodyChildren.add(caseDataVO);
                    } else {
                        bodyChildren.add(CaseDataUtils.buildSimpleCaseData(null, nestedParameter, PassValueFromTypeEnum.REQ_BODY));
                    }
                });
                //计算参数key
                ApiCenterUtils.geneReqBodyKeyV2(apiId + "/request/body", bodyChildren);
                bodyData.setChildren(bodyChildren);
                requestChildren.add(bodyData);
            }
        }

        apiRequest.setChildren(requestChildren);
        result.setRequest(apiRequest);

        //处理response
        List<ApiResp> respList = new ArrayList<>();
        for (ApiResponse apiResponse : apiInfo.getResponses()) {
            ApiResp apiResp = new ApiResp();
            apiResp.setCode(apiResponse.getCode());
            apiResp.setRespId(apiResponse.getRespId());
            apiResp.setMediaType(apiResponse.getMediaType());
            apiResp.setMessage(apiResponse.getMessage());

            List<CaseDataVO> apiRespChildren = new ArrayList<>(4);

            SchemaInfo schemaInfo = apiResponse.getSchema();
            List<HeaderParameter> respHeadParameters = apiResponse.getHeaders();
            if (CollectionUtils.isNotEmpty(respHeadParameters)) {
                CaseDataVO headData = new CaseDataVO();
                headData.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/header"));
                headData.setName("header");
                headData.setType("object");
                headData.setFromType(PassValueFromTypeEnum.REP_HEAD.getCode());
                List<CaseDataVO> headDataList = CaseDataUtils.buildSimpleCaseData(null, respHeadParameters, PassValueFromTypeEnum.REP_HEAD);
                //计算参数key
                headDataList.forEach(dataVO -> dataVO.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/header/" + dataVO.getName())));
                headData.setChildren(headDataList);
                apiRespChildren.add(headData);
            }

            /**
             -- 原接口
             "schema": {
             "description": "根节点",
             "name": "ROOT",
             "parameters": [],
             "required": true,
             "type": "integer"
             }
             -- diff接口
             "schema": {
             "description": "根节点",
             "name": "ROOT",
             "parameters": [
                {
                "deprecated": false,
                "description": "根节点",
                "isRoot": true,
                "name": "ROOT",
                "required": true,
                "type": "integer",
                "uniqued": false
                }
             ],
             "required": true
             }
             --now
             "schema": {
             "description": "根节点",
             "name": "ROOT",
             "required": true,
             "type": "integer"
             }
             */
            if (schemaInfo != null && CollectionUtils.isNotEmpty(schemaInfo.getParameters())) {
                CaseDataVO bodyData = new CaseDataVO();
                bodyData.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/body"));
                bodyData.setName("body");
                //有问题？？type??
                bodyData.setType(schemaInfo.getType());
                //List<CaseDataVO> bodyChildren = new ArrayList<>(schemaInfo.getParameters().size());
                List<CaseDataVO> bodyChildren = new ArrayList<>();
                //变更接口 /apis/{apiId}:diff 多了一层children
                List<NestedParameter> parameters = schemaInfo.getParameters();
                NestedParameter rootTypeParameter=new NestedParameter();
                if(flag==1 && CollectionUtils.isNotEmpty(parameters)){
                    //引用CommonResp模型
                    bodyData.setDescription(parameters.get(0).getDescription());
                    //false
                    bodyData.setDeprecated(parameters.get(0).getDeprecated());
                    //CHG
                    bodyData.setOp(parameters.get(0).getOp());
                    bodyData.setDiffList(parameters.get(0).getDiffList());
                    parameters=parameters.get(0).getChildren();
                    rootTypeParameter = schemaInfo.getParameters().get(0);
                }

                if(CollectionUtils.isEmpty(parameters)&&!"object".equals(rootTypeParameter.getType()) && !"array".equals(rootTypeParameter.getType())){
                    //respBody不是json，直接就是基本类型，例如：字符串、整型、bool值
                    bodyData.setType(rootTypeParameter.getType());
                    CaseDataVO child = new CaseDataVO();
                    child.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/body/" + schemaInfo.getName()));
                    child.setFromType(PassValueFromTypeEnum.REP_BODY.getCode());
                    child.setName(schemaInfo.getName());
                    //child.setType(schemaInfo.getType());
                    child.setType(rootTypeParameter.getType());
                    child.setDescription(schemaInfo.getDescription());

                    bodyData.setChildren(ImmutableList.of(child));
                    apiRespChildren.add(bodyData);
                }else{
                    parameters.forEach(nestedParameter -> {
                        if (CollectionUtils.isNotEmpty(nestedParameter.getChildren())) {
                            CaseDataVO caseDataVO = CaseDataUtils.buildSimpleCaseData(null,
                                    nestedParameter, PassValueFromTypeEnum.REP_BODY);
                            List<CaseDataVO> children = new ArrayList<>(nestedParameter.getChildren().size());
                            for (NestedParameter parameter1 : nestedParameter.getChildren()) {
                                children.add(buildRespBodyDataVO(null, parameter1));
                            }
                            caseDataVO.setChildren(children);
                            bodyChildren.add(caseDataVO);
                        } else {
                            bodyChildren.add(CaseDataUtils.buildSimpleCaseData(null, nestedParameter, PassValueFromTypeEnum.REP_BODY));
                        }
                    });
                    //计算参数key
                    ApiCenterUtils.geneReqBodyKeyV2(apiId + "/response/" + apiResponse.getCode() + "/body", bodyChildren);
                    bodyData.setChildren(bodyChildren);
                    apiRespChildren.add(bodyData);
                }
            } else if (schemaInfo != null && !"object".equals(schemaInfo.getType()) && !"array".equals(schemaInfo.getType()) && CollectionUtils.isEmpty(schemaInfo.getParameters())) {
                //respBody不是json，直接就是基本类型，例如：字符串、整型、bool值
                CaseDataVO bodyData = new CaseDataVO();
                bodyData.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/body"));
                bodyData.setName("body");
                bodyData.setType(schemaInfo.getType());

                CaseDataVO child = new CaseDataVO();
                child.setParamKey(EncryptUtils.geneMd5(apiId + "/response/" + apiResponse.getCode() + "/body/" + schemaInfo.getName()));
                child.setFromType(PassValueFromTypeEnum.REP_BODY.getCode());
                child.setName(schemaInfo.getName());
                child.setType(schemaInfo.getType());
                child.setDescription(schemaInfo.getDescription());

                bodyData.setChildren(ImmutableList.of(child));
                apiRespChildren.add(bodyData);
            }
            apiResp.setChildren(apiRespChildren);

            respList.add(apiResp);
        }
        result.setResponse(respList);
        return result;
    }

}
