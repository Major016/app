package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/12/6 16:18
 **/
@Data
public class SwapParamReq {

    //源参数
    @NotNull(message = "选择参数不能为空")
    private String  originParamKey;

    //目标参数
    @NotNull(message = "目标参数不能为空")
    private String targetParamKey;
}
