package cn.caijiajia.htestengine.core.parse;

import cn.caijiajia.htestengine.domain.CaseDataDO;
import cn.caijiajia.htestengine.dto.ApiCaseRespActualParam;
import cn.caijiajia.htestengine.dto.ValueDetailResultDTO;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
public abstract class AbstractParamParse {

    @Resource
    protected ParamParseFactory paramParseFactory;

    /** 解析拿到参数值，具体的参数解析器需实现该方法
     * @param flowCaseId 流程用例ID
     * @param caseId     用例ID
     * 若为单用例，则flowCaseId = caseId；若为子用例，则flowCaseId=流程用例ID，caseId=子用例ID
     * */
    public abstract Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO);

    /**
     * 若子类重写此方法，则执行子类方法；否则执行父类方法
     * @param flowCaseId
     * @param caseId
     * @param valueDetailResultDTO
     * @param inputActualParamList
     * @param caseDataDOList
     * @return
     */
    public Object doParse(Long flowCaseId, Long caseId, ValueDetailResultDTO valueDetailResultDTO, List<ApiCaseRespActualParam> inputActualParamList,List<CaseDataDO> caseDataDOList){
        return doParse(flowCaseId,caseId,valueDetailResultDTO);
    }

    public Object doParse(Long flowCaseId, Long caseId, String env, String reqText, String respText,ValueDetailResultDTO valueDetailResultDTO,List<ApiCaseRespActualParam> inputActualParamList){
        return doParse(flowCaseId,caseId,valueDetailResultDTO);
    }

}
