package cn.caijiajia.htestauto.common.vo;

import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/3
 */
@Data
public class ParseSqlResultVO {

    /** 输入参数 */
    private List<CaseActionParamDTO> inputParam;

    /** 输出参数 */
    private List<CaseActionParamDTO> outputParam;
}
