package cn.caijiajia.htestauto.service.parse;

import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.domain.MockConfFunction;
import cn.caijiajia.htestauto.dto.FuncReturnValue;
import cn.caijiajia.htestauto.dto.ValueDetailResultDTO;
import cn.caijiajia.htestauto.dto.enums.MockReqSourceEnum;
import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.service.mock.MockConfFunctionService;
import cn.caijiajia.htestauto.utils.ExecuteJavaScriptUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.PathNotFoundException;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 16:13
 **/

@Component
@Slf4j
public class FunctionParse extends AbstractParamParse implements InitializingBean {

    private static final Faker faker = new Faker(Locale.CHINA);

    @Resource
    private MockConfFunctionService mockConfFunctionService;

    @Resource
    private AppInfo appInfo;

    private static final List<String> H_TEST_AUTO_BUILD_IN_FUN = ImmutableList.of("getReqHeaderValue", "getReqPathValue", "getReqQueryValue", "getReqBodyValue", "faker");

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.FUNCTION.getCode(), this);
    }

    @Override
    public Object doParse(Long sceneId, ValueDetailResultDTO valueDetailResultDTO) {
        return null;
    }

    @Override
    public Object doParse(Long sceneId, ValueDetailResultDTO valueDetailResultDTO, MockRespRequest mockRespRequest, String sourceType) {

        //1、查询函数列表
        MockConfFunction functionDO = mockConfFunctionService.getById(Long.valueOf(valueDetailResultDTO.getId()));
        if(functionDO==null){
            throw new HTestAutoException("未找到函数："+valueDetailResultDTO.getId());
        }

        List<Object> inputParams = valueDetailResultDTO.getChildren().stream()
                .map(ValueDetailResultDTO::getActualValue)
                .collect(Collectors.toList());

        List<Object> paramObjects = inputParams.stream().map(Object.class::cast).collect(Collectors.toList());

        //详细代码
        String codeDetail = functionDO.getCodeDetail();

        //执行函数
        String functionName = functionDO.getFunctionName();

        if (H_TEST_AUTO_BUILD_IN_FUN.contains(functionName)) {
            if (inputParams.isEmpty() || inputParams.get(0) == null) {
                throw new HTestAutoException("内置函数参数不能为空");
            }
            String inputValue = String.valueOf(inputParams.get(0));
            log.info("内置函数[{}]，InputValue={}", functionName, inputValue);
            switch (functionName) {
                case "getReqHeaderValue":
                    return getReqHeaderValue(inputValue, mockRespRequest.getHeaders());
                case "getReqPathValue":
                    return getReqPathValue(inputValue, mockRespRequest.getClearUrl(), sourceType);
                case "getReqQueryValue":
                    return getReqQueryValue(inputValue, mockRespRequest.getParameterMap());
                case "getReqBodyValue":
                    return getReqBodyValue(inputValue, mockRespRequest.getRequestBody());
                case "faker":
                    return buildFaker(inputValue);
            }
        }

        FuncReturnValue returnValue = ExecuteJavaScriptUtils.execute(functionName, paramObjects, codeDetail);
        if (returnValue.getCode() != 0) {
            log.error("执行脚本出错,函数名={},returnValue.getReturnValue={}", valueDetailResultDTO.getName(),returnValue.getReturnValue());
            throw new HTestAutoException(String.format("执行脚本出错,函数名%s,实际异常信息：%s",valueDetailResultDTO.getName(),returnValue.getReturnValue()));
        }
        return String.valueOf(returnValue.getReturnValue());
    }


    private Object buildFaker(String inputValue) {
        if (StringUtils.isBlank(inputValue)) {
            throw new HTestAutoException("faker参数不能为空");
        }
        // 1. 兼容 a.xx('1','2') => #{a.xx '1' '2'}
        String expr = inputValue
                .replaceAll("\\(", " ")
                .replaceAll("\\)", "")
                .replaceAll(",", " ");
        expr = "#{" + expr + "}";
        try {
            return faker.expression(expr);
        } catch (Exception e) {
            log.error("faker表达式调用失败, inputValue={}, expr={}", inputValue, expr, e);
            return "faker方法调用失败";
        }
    }

    private Object getReqBodyValue(String inputValue, String requestBody) {
        if (StringUtils.isBlank(requestBody)) {
            log.warn("请求体为空");
            return "";
        }

        if (StringUtils.isBlank(inputValue)) {
            return requestBody;
        }

        try {
            JSONObject body = JSONObject.parseObject(requestBody);
            try {
                Object value = JsonPath.read(body, "$." + inputValue);
                return value != null ? value : "";
            } catch (PathNotFoundException e) {
                return "路径在请求体中不存在，返回错误信息";
            } catch (Exception e) {
                log.debug("解析 JSONPath 时发生异常", e);
                return "";
            }
        } catch (Exception e) {
            log.debug("请求体不是 JSON 格式，返回原始内容");
            return requestBody;
        }
    }

    private Object getReqQueryValue(String inputValue, Map<String, String[]> parameterMap) {
        if (parameterMap == null) {
            log.warn("参数映射为空");
            return "";
        }
        String[] values = parameterMap.get(inputValue);
        return values != null && values.length > 0 ? values[0] : "";
    }

    private Object getReqPathValue(String inputValue, String clearUrl, String sourceType) {
        if (StringUtils.isBlank(clearUrl)) {
            log.warn("清除后的URL为空");
            return "";
        }
        if (!clearUrl.startsWith("/")) {
            clearUrl = "/" + clearUrl;
        }
        String[] pathParts = clearUrl.split("/");
        int index = Integer.parseInt(inputValue);
        // fix生产环境的请求路径
        if (appInfo.getEnv().equals(Env.prod) && MockReqSourceEnum.FEIGN.getType().equals(sourceType)) {
            index = index + 8;
        } else if (MockReqSourceEnum.GATEWAY.getType().equals(sourceType)) {
            index = index + 6;
        }
        log.info("当前路径为={}, index={}", inputValue, index);
        return index >= 0 && index < pathParts.length ? pathParts[index] : "";
    }

    private Object getReqHeaderValue(String inputValue, Map<String, String> headers) {
        if (headers == null) {
            log.warn("请求头为空");
            return "";
        }
        return headers.getOrDefault(inputValue, "");
    }
//
//    public static void main(String[] args) {
//        FunctionParse functionParse = new FunctionParse();
//        // 测试常用faker字段
//        System.out.println("name.firstName: " + functionParse.buildFaker("name.firstName()"));
//        System.out.println("address.city: " + functionParse.buildFaker("address.city()"));
//        System.out.println("phoneNumber.cellPhone: " + functionParse.buildFaker("phoneNumber.cellPhone()"));
//        System.out.println("date.duration: " + functionParse.buildFaker("date.duration('5','DAYS')"));
//        System.out.println("date.duration: " + functionParse.buildFaker("date.duration('5','30', 'SECONDS')"));
////        System.out.println("date.between: " + functionParse.buildFaker("date.between('2022-01-01','2022-12-31')"));
//        System.out.println("date.birthday: " + functionParse.buildFaker("commerce.price('20','30','¥')"));
//        // 测试非法字段date.duration '5' 'DAYS'
////        System.out.println("notExist: " + functionParse.buildFaker("notExist"));
//    }
}
