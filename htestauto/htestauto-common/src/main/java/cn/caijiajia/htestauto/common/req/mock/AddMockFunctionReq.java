package cn.caijiajia.htestauto.common.req.mock;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/7/7 18:10
 **/

@Data
public class AddMockFunctionReq {

    private Long id;

    /** 函数功能说明 */
    private String name;

    /** 函数名,唯一 */
    private String functionName;

    private String description;

    /** 详细代码 */
    private String codeDetail;


    private String createdBy;

    private String updatedBy;



}
