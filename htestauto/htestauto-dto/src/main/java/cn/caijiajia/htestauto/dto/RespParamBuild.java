package cn.caijiajia.htestauto.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 16:19
 **/
@Data
public class RespParamBuild {

    //实际值列表
    List<ApiRespActualParam> actualParamList;

    //接口定义
    List<CaseDataVO> finalReqCaseDataVOList;
}
