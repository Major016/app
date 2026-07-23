package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestauto.dto.CaseDataVO;
import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/6/17 19:15
 **/
@Data
public class ReqParamBuild {

    List<ApiCaseRespActualParam> actualParamList;

    List<CaseDataVO> finalReqCaseDataVOList;

}
