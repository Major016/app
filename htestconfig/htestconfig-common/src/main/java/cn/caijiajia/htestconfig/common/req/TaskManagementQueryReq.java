package cn.caijiajia.htestconfig.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class TaskManagementQueryReq extends PageBaseQuery {

    /**
     * 任务标题
     */
    private String title;

    /**
     * 任务类型：需求分析|规则程序|用例生成
     */
    private List<String> taskTypeList;

    /**
     * 文本分析方式：1-全文|2-切片
     */
    private List<Integer> analysisTypeList;

    /**
     * 处理方式：1-批量处理|2-即时聊天
     */
    private List<Integer> processModeList;

    /**
     * 是否使用缓存：0-不使用|1-使用
     */
    private Integer isCache;

    /**
     * 处理状态：待处理|处理中|处理完成
     */
    private List<String> processStatusList;

    /**
     * 产品名称，如：P0093-催收平台、P0097-呼叫中心
     */
    private String productName;

    /**
     * Wiki页面ID，如：381891440
     */
    private String sourceKey;

    /**
     * Wiki页面title名称
     */
    private String sourceName;

    /**
     * 需求提出人中文名
     */
    private String requester;

    /**
     * REQ编号，如：REQ-1008
     */
    private String reqNo;

    /**
     * REQ名称
     */
    private String reqName;

    /**
     * 文本模型
     */
    private String textModel;

    /**
     * 视觉语言模型
     */
    private String vlModel;

    /**
     * 开始时间
     */
    private LocalDateTime startedAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 处理耗时（秒）
     */
    private Long duration;

    /**
     * 是否删除：0-未删除|1-已删除
     */
    private Integer isDel;

    /**
     * 创建人中文名
     */
    private String createdBy;

    /**
     * 更新人中文名
     */
    private String updatedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;


    private LocalDateTime createdAtEnd;

    private LocalDateTime createdAtStart;

}
