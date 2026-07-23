package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/28 20:21
 **/
@Data
public class EntityStatusTurnReq {

    private Long caseId;

    @NotNull(message = "id不能为空")
    private Long Id;

    /** true为片段,false为步骤 */
    private Boolean isRoot;

    /** ON 、OFF */
    private String curStatus;
}
