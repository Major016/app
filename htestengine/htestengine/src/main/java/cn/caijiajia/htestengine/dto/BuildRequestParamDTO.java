package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestauto.dto.CaseDataWithActualVO;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/31
 */
@Data
public class BuildRequestParamDTO extends ExecuteMetaDTO {

    /** 参数的实际值 */
    private List<CaseDataWithActualVO> paramValues;

    /** 接口定义，自定义格式 */
    private ApiDefinition apiDefinition;
}
