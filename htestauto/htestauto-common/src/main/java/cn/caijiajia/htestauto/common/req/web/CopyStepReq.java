package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 16:34
 **/
@Data
public class CopyStepReq extends StepPlaceParam {

    /** 片段ID*/
    private Long sectionId;

    /** 复制步骤的ID*/
    private Long copyStepId;

}
