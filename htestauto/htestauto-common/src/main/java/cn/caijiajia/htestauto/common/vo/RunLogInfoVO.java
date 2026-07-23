package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
public class RunLogInfoVO {

    private Long id;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 测试对象类型
     */
    private Integer entityType;

    /**
     * 用例ID
     */
    private Long caseId;

    /** 用例名称 */
    private String caseName;

    /**
     * @see cn.caijiajia.htestauto.dto.enums.CaseTypeEnum
     * */
    private Integer caseType;

    /** 只有子用例存在该值，因为流程用例支持继续执行 */
    private Integer runTimes;

    /**
     * 父执行记录logId，即子用例对应的流程用例执行logId
     */
    private Long parentRunLogId;

    /**
     * 执行环境，DEV/SIT/PRE
     */
    private String runEnv;

    /**
     * 执行状态
     */
    private Integer runStatus;

    /**
     * 执行耗时
     */
    private Long runDuration;

    /**
     * 执行开始时间戳，毫秒
     */
    private Long runStart;

    /**
     * 执行结束时间戳，毫秒
     */
    private Long runEnd;

    /**
     * 执行人中文名
     */
    private String runBy;

    /**
     * 执行结果
     */
    private String runResult;
}
