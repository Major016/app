package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestauto.dto.CaseDataVO;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/16
 */
@Data
public class HTestAutoCaseDataResp {

    private Integer code;

    private String message;

    private List<CaseDataVO> data;
}
