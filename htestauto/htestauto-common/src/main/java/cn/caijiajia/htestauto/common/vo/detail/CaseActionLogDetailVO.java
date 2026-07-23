package cn.caijiajia.htestauto.common.vo.detail;

import cn.caijiajia.htestauto.dto.ActionParamDetail;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/11
 */
@Data
public class CaseActionLogDetailVO {

    private Long id;

    /** 执行结果
     * @see cn.caijiajia.htestauto.dto.enums.RunStatusEnum
     * */
    private Integer runStatus;

    /** 名称 */
    private String name;

    /** 环境，DEV/SIT */
    private String env;

    /** 数据源ID */
    private Long datasourceId;

    /** 数据源名称 */
    private String datasourceName;

    /** 类型,1-数据源；2-数据服务
     * */
    private Integer type;

    /** 前后置动作,1-前置动作；2-后置动作
     * @see cn.caijiajia.htestauto.dto.enums.CaseActionType
     * */
    private Integer category;

    /** 执行次数 */
    private Integer executeTime;

    /** 后置动作执行时机
     * @see cn.caijiajia.htestauto.dto.enums.PostActionTriggerEnum
     * */
    private Integer triggerMode;

    /** SQL脚本内容 */
    private String content;

    /** 输入参数，实际值 */
    private List<ActionParamDetail> inputParam;

    /** 输出参数，实际值 */
    private List<ActionParamDetail> outputParam;

    /** 顺序 */
    private Integer sort;
}
