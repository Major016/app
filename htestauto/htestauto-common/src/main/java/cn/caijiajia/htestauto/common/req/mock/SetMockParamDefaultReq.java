package cn.caijiajia.htestauto.common.req.mock;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/7/7 16:18
 **/

@Data
public class SetMockParamDefaultReq {

    /** 用例ID */
    private Long sceneId;

    /** 参数key */
    private String paramKey;

    /** 值的类型
     * 1-常值
     * 2-复合型
     * 3-数据库用例
     * */
    private Integer valueType;

    /** 环境 */
    private String env;

    /** 默认值 */
    private Object defaultValue;

    /** 示例值 */
    private Object example;

    private List<SetMockParamDefaultReq> children;

    /** 父节点key */
    private String parentKey;

    /** 时间戳 */
    private Long paramSeq;
}
