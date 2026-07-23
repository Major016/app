package cn.caijiajia.htestauto.dto;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/31
 * 前后置动作的执行详情，对应run_log_detail中content字段
 */
@Data
public class ActionRunLogContent {

    private Long id;

    /** 前后置动作名称 */
    private String name;

    /** 环境 */
    private String env;

    /** 数据源ID */
    private Long datasourceId;

    /** 数据源名称 */
    private String datasourceName;

    /** 原始sql */
    private String content;

    /** 输入参数，带实际值 */
    private List<ActionParamDetail> inputParam;

    /** 输出参数，带实际值 */
    private List<ActionParamDetail> outputParam;

    /** 执行次数 */
    private Integer executeTime;

    /** 后置动作执行时机
     * @see cn.caijiajia.htestauto.dto.enums.PostActionTriggerEnum
     * */
    private Integer triggerMode;

    private Integer sort;

    private Integer type;

    /** 执行结果
     * @see cn.caijiajia.htestauto.dto.enums.RunStatusEnum
     * */
    private Integer runStatus;
}
