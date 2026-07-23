package cn.caijiajia.htestauto.common.req.func;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/12 9:59
 **/
@Data
public class AddSubFuncReq {


    /**
     * 功能模块id
     */
    @NotNull(message = "parentId不能为空")
    private Long parentId;

    /**
     * 功能说明
     */
    private String name;


    private String codeDetail;


}
