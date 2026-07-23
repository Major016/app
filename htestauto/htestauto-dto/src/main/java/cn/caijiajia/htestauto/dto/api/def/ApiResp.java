package cn.caijiajia.htestauto.dto.api.def;

import cn.caijiajia.htestauto.dto.CaseDataVO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/28
 */
@Data
public class ApiResp {

    private Integer code;

    private String mediaType = "application/json";

    private String message;

    private String respId;

    private List<CaseDataVO> children;
}
