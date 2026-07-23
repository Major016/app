package cn.caijiajia.htestauto.service.parse;

import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.domain.StandardMockRespData;
import cn.caijiajia.htestauto.dto.ApiRespActualParam;
import cn.caijiajia.htestauto.dto.ValueDetailResultDTO;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 16:08
 **/
public abstract class AbstractParamParse {

    @Resource
    protected ParamParseFactory paramParseFactory;

    /** 解析拿到参数值，具体的参数解析器需实现该方法
     * @param sceneId     用例ID
     * 若为单用例，则flowCaseId = caseId；若为子用例，则flowCaseId=流程用例ID，caseId=子用例ID
     * */
    public abstract Object doParse(Long sceneId, ValueDetailResultDTO valueDetailResultDTO);

    public Object doParse(Long sceneId, ValueDetailResultDTO valueDetailResultDTO,MockRespRequest mockRespRequest, String sourceType) {
        return doParse(sceneId,valueDetailResultDTO);
    }

    /**
     * 若子类重写此方法，则执行子类方法；否则执行父类方法
     * @param sceneId
     * @param valueDetailResultDTO
     * @param inputActualParamList
     * @return
     */
    public Object doParse(Long sceneId, ValueDetailResultDTO valueDetailResultDTO, List<ApiRespActualParam> inputActualParamList){
        return doParse(sceneId,valueDetailResultDTO);
    }

    public Object doParse(Long sceneId, String env, String reqText, String respText,ValueDetailResultDTO valueDetailResultDTO,List<ApiRespActualParam> inputActualParamList){
        return doParse(sceneId,valueDetailResultDTO);
    }
}
