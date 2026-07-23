package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/10/9 13:53
 **/
@Data
public class EditConfFieldReq {

    @NotNull
    private Long id;

    /** 默认值 */
    private String value;

    /** 参数说明 */
    private String description;
}
