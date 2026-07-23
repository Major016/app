package cn.caijiajia.htestengine.core;

import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestengine.core.parse.AbstractParamParse;
import cn.caijiajia.htestengine.core.parse.ParamParseFactory;
import cn.caijiajia.htestengine.domain.CaseDataDO;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Component
@Slf4j
public class ParamParseComp {

    @Resource
    private ParamParseFactory paramParseFactory;

    /** 复合型参数值的解析入口 */
    public ValueDetailResultDTO parse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailDTO) {
        if (CollectionUtils.isNotEmpty(valueDetailDTO.getChildren())) {
            for (ValueDetailResultDTO child : valueDetailDTO.getChildren()) {
                child.setEnv(valueDetailDTO.getEnv()); //把父节点的env参数，传给子节点
                parse(flowCaseId, caseId, child);
            }
        }
        AbstractParamParse parser = paramParseFactory.getByType(ValueDetailTypeEnum.getByAlias(valueDetailDTO.getType()).getCode());
        valueDetailDTO.setActualValue(parser.doParse(flowCaseId, caseId, valueDetailDTO));
        return valueDetailDTO;
    }

    /**
     * 为了解决 复合型数据中请求参数引用请求参数的问题
     * @param flowCaseId
     * @param caseId
     * @param valueDetailDTO
     * @param inputActualParamList
     * @param caseDataDOList
     * @return
     */
    public ValueDetailResultDTO parse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailDTO, List<ApiCaseRespActualParam> inputActualParamList, List<CaseDataDO> caseDataDOList) {
        if (CollectionUtils.isNotEmpty(valueDetailDTO.getChildren())) {
            for (ValueDetailResultDTO child : valueDetailDTO.getChildren()) {
                child.setEnv(valueDetailDTO.getEnv()); //把父节点的env参数，传给子节点
                parse(flowCaseId, caseId, child,inputActualParamList,caseDataDOList);
            }
        }
        AbstractParamParse parser = paramParseFactory.getByType(ValueDetailTypeEnum.getByAlias(valueDetailDTO.getType()).getCode());
        valueDetailDTO.setActualValue(parser.doParse(flowCaseId, caseId, valueDetailDTO,inputActualParamList,caseDataDOList));
        return valueDetailDTO;
    }

    public ValueDetailResultDTO parse(Long flowCaseId,Long caseId, String env, String reqText, String respText,ValueDetailResultDTO valueDetailDTO,List<ApiCaseRespActualParam> inputActualParamList) {
        if (CollectionUtils.isNotEmpty(valueDetailDTO.getChildren())) {
            for (ValueDetailResultDTO child : valueDetailDTO.getChildren()) {
                parse(flowCaseId, caseId, env, reqText, respText,child,inputActualParamList);
            }
        }
        AbstractParamParse parser = paramParseFactory.getByType(ValueDetailTypeEnum.getByAlias(valueDetailDTO.getType()).getCode());
        valueDetailDTO.setActualValue(parser.doParse(flowCaseId, caseId,env, reqText, respText,valueDetailDTO,inputActualParamList));
        return valueDetailDTO;
    }

}
