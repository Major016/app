package cn.caijiajia.htestauto.common.vo;

import cn.caijiajia.htestauto.common.req.AddConfVariableReq;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/1
 */
@Data
public class ConfVariableVO extends AddConfVariableReq {

    private Long id;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
