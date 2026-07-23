package cn.caijiajia.htestauto.dto.api.def;

import cn.caijiajia.htestauto.dto.CaseDataVO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/27
 */
@Data
public class ApiRequest {

    /** 例如: application/json */
    private String mediaType = "application/json";

    private List<CaseDataVO> children;

}
