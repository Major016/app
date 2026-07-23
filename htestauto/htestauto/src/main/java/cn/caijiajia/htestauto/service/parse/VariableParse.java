package cn.caijiajia.htestauto.service.parse;

import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.dto.ValueDetailResultDTO;
import cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum;
import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.stream.Collectors;

/**
 * 断言会调用
 * @author chenxiao
 * @date 2024/1/30
 */
@Component
@Slf4j
public class VariableParse extends AbstractParamParse implements InitializingBean {

    /** 标记取当前参数，对应conf_variable中value */
    private static final String RESPONSE_TEXT = "responseText";

    private static final String MOCK_REQUEST = "mockRequest";

    private static final String REQ_BODY = "reqBody";

    private static final String REQ_HEADER = "reqHeader";

    private static final String REQ_QUERY = "reqQuery";
    private static final String REQ_PATH = "reqPath";

    public static final String MOCK_SCENE_REQ_REDIS_KEY_FORMAT = "reqText_%s";

    @Resource
    private RedisUtils redisUtils;

    @Override
    public Object doParse( Long sceneId, ValueDetailResultDTO valueDetailResultDTO) {
        String name = valueDetailResultDTO.getName();

        //从redis中取
        String mockRespRequest = redisUtils.getKeyValue(String.format(MOCK_SCENE_REQ_REDIS_KEY_FORMAT, sceneId));

        if(MOCK_REQUEST.equals(name)){
            return mockRespRequest;
        }

        return name;
    }

    @Override
    public Object doParse(Long sceneId, ValueDetailResultDTO valueDetailResultDTO, MockRespRequest mockRespRequest, String sourceType) {

        String name = valueDetailResultDTO.getName();

        if(MOCK_REQUEST.equals(name)){
            return JSON.toJSONString(mockRespRequest);
        }

        if(REQ_BODY.equals(name)){
            return JSON.toJSONString(mockRespRequest.getRequestBody());
        }

        if(REQ_HEADER.equals(name)){
            return JSON.toJSONString(mockRespRequest.getHeaders());
        }

        if(REQ_QUERY.equals(name)){
            return JSON.toJSONString(mockRespRequest.getParameterMap());
        }

        return name;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.VAR.getCode(), this);
    }
}
