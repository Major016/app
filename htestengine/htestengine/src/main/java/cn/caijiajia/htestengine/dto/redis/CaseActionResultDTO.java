package cn.caijiajia.htestengine.dto.redis;

import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/31
 */
@Data
public class CaseActionResultDTO {

    private List<CaseActionBasicParam> inputParam;

    private List<CaseActionBasicParam> outputParam;
}
