package cn.caijiajia.htestauto.common.req;

import lombok.Data;


/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/5/11 9:57
 */
@Data
public class AddConfFunctionReq {

    /** 函数名,唯一 */
    private String functionName;

    /** 函数功能说明 */
    private String name;

    /** 代码类型，例如：python */
    private String codeType;

    private String engine;

    /** 性质 1-系统内置;2-自定义 */
    private String type;

    private String description;

    /** 详细代码 */
    private String codeDetail;

    /** 参数个数 */
    private Integer paramNum;

    /** 状态。1-有效,0-无效 */
    private Integer status;

    /** 负责人 */
    private String owner;

}
