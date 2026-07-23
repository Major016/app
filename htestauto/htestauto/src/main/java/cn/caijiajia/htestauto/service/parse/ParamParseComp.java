package cn.caijiajia.htestauto.service.parse;

import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.dto.ApiRespActualParam;
import cn.caijiajia.htestauto.dto.ValueDetailResultDTO;
import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 16:07
 **/

@Component
@Slf4j
public class ParamParseComp {
    @Resource
    private ParamParseFactory paramParseFactory;

    /** 复合型参数值的解析入口 */
    public ValueDetailResultDTO parse(Long sceneId, ValueDetailResultDTO valueDetailDTO) {
        if (CollectionUtils.isNotEmpty(valueDetailDTO.getChildren())) {
            for (ValueDetailResultDTO child : valueDetailDTO.getChildren()) {
                parse(sceneId, child);
            }
        }
        AbstractParamParse parser = paramParseFactory.getByType(ValueDetailTypeEnum.getByAlias(valueDetailDTO.getType()).getCode());
        valueDetailDTO.setActualValue(parser.doParse(sceneId, valueDetailDTO));
        return valueDetailDTO;
    }

    public ValueDetailResultDTO parse(Long sceneId, ValueDetailResultDTO valueDetailDTO, MockRespRequest mockRespRequest, String sourceType) {
        if (CollectionUtils.isNotEmpty(valueDetailDTO.getChildren())) {
            for (ValueDetailResultDTO child : valueDetailDTO.getChildren()) {
                parse(sceneId, child, mockRespRequest, sourceType);
            }
        }
        AbstractParamParse parser = paramParseFactory.getByType(ValueDetailTypeEnum.getByAlias(valueDetailDTO.getType()).getCode());
        valueDetailDTO.setActualValue(parser.doParse(sceneId, valueDetailDTO, mockRespRequest, sourceType));
        return valueDetailDTO;
    }
    /**
     * 为了解决 复合型数据中请求参数引用请求参数的问题
     * @param sceneId
     * @param valueDetailDTO
     * @param inputActualParamList
     * @return
     */
    public ValueDetailResultDTO parse(Long sceneId, ValueDetailResultDTO valueDetailDTO, List<ApiRespActualParam> inputActualParamList) {
        if (CollectionUtils.isNotEmpty(valueDetailDTO.getChildren())) {
            for (ValueDetailResultDTO child : valueDetailDTO.getChildren()) {
                parse(sceneId, child,inputActualParamList);
            }
        }
        AbstractParamParse parser = paramParseFactory.getByType(ValueDetailTypeEnum.getByAlias(valueDetailDTO.getType()).getCode());
        if(parser==null){
            throw new HTestAutoException("解析器为空");
        }
        valueDetailDTO.setActualValue(parser.doParse(sceneId, valueDetailDTO,inputActualParamList));
        return valueDetailDTO;
    }

    public ValueDetailResultDTO parse(Long sceneId, String env, String reqText, String respText,ValueDetailResultDTO valueDetailDTO,List<ApiRespActualParam> inputActualParamList) {
        if (CollectionUtils.isNotEmpty(valueDetailDTO.getChildren())) {
            for (ValueDetailResultDTO child : valueDetailDTO.getChildren()) {
                parse(sceneId, env, reqText, respText,child,inputActualParamList);
            }
        }
        AbstractParamParse parser = paramParseFactory.getByType(ValueDetailTypeEnum.getByAlias(valueDetailDTO.getType()).getCode());
        valueDetailDTO.setActualValue(parser.doParse(sceneId,env, reqText, respText,valueDetailDTO,inputActualParamList));
        return valueDetailDTO;
    }

}
