package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Data
public class CaseDataAction{

    @Id
    private Long id;

    /** 用例ID */
    private Long caseId;

    /** 类型，1-数据源 2-数据服务 3-函数 */
    private Integer type;

    /** 名称 */
    private String name;

    /** 环境，DEV/SIT */
    private String env;

    /** 动作类型，1-前置动作；2-后置动作
     * @see cn.caijiajia.htestauto.dto.enums.CaseActionType
     * */
    private Integer category;

    /** 脚本内容 */
    private String content;

    /** 输入参数,json格式
     * 例如：[{"paramName":"参数名","paramValue":"值","valueType":2, "valueDetail":valueDetailVO}]
     * */
    private String inputParam;

    /** 输出参数，json格式
     * 例如：[{"paramName":"参数名","paramValue":"值","valueType":2, "valueDetail":valueDetailVO}]
     * */
    private String outputParam;

    /** 执行次数 */
    private Integer executeTime;

    /** 数据源ID */
    private Long datasourceId;

    /** 后置动作执行时机，1-总是执行；2-成功时执行；3-失败时执行
     * @see cn.caijiajia.htestauto.dto.enums.PostActionTriggerEnum
     * */
    private Integer triggerMode;

    /** 前置动作排序 */
    private Integer sort;

    /** 动作唯一key */
    private String actionKey;

    /** 创建人 */
    private String createdBy;

    /** 更新人 */
    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
