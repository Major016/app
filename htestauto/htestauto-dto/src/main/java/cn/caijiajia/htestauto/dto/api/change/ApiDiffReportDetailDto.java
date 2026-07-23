package cn.caijiajia.htestauto.dto.api.change;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/9/4 11:07
 **/
@Getter
@Setter
public class ApiDiffReportDetailDto {
    /**
     * 主键
     */
    private Long id;
    /**
     * 报告ID,DF_应用名_时间戳
     */
    private String reportId;
    /**
     * API唯一标识
     */
    private String apiId;
    /**
     * 应用名
     */
    private String context;
    /**
     * api方法
     */
    private String method;
    /**
     * api路径
     */
    private String url;
    /**
     * api 详情
     */
    private String apiJson;
    /**
     * 对比api json，可能是设计稿，也可能是正式版，可能为空。json 格式
     */
    private String apiVsJson;
    /**
     * api版本。json 格式
     */
    private String apiVersion;
    /**
     * api对比版本
     */
    private String apiVsVersion;
    /**
     * 变更类型. BREAKING破坏性变更; NON_BREAKING 非破坏性变更
     */
    private Boolean dsLoss;
    /**
     * 对比差异类型
     */
    private ApiDiffType diffType;

    /**
     * 操作id
     */
    private String operationId;

    /**
     * 对比目标
     */
    private VsGoalType vsGoal;

    /**
     * 在上线阶段时，如果不缺少设计，当时的设计版本
     */
    private String dsVersion;

    /**
     * 对比阶段
     */
    private VsGoalType vsPhase;

    /**
     * 创建时间，传过来的时间有问题，导致转化失败
     */
//    private LocalDateTime createdAt;


}
