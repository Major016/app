package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/3
 * 添加用例传值
 */
@Data
public class AddPassValueReq {

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env = "SIT";

    /** 标题 */
    private String title;

    /** 名称 */
    private String name;

    /** 来源类型
     * @see cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum
     * */
    private Integer fromType;

    /** 当valueType=1，则fromId=参数key */
    private String fromId;

    /** 运算符
     * 1-内置；2-自定义
     * */
    private Integer valueType;

    /** value
     * valueType=1,则value=传值；
     * valueType=2,则value=组装后的字符串形式
     * */
    private String value;

    private Integer timeout;

    /** 复合型参数实际json格式 */
    private ValueDetailDTO valueDetail;

    private Long stepId;

}
