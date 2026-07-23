package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/3/19
 */
@Data
public class CaseDataScript {

    @Id
    private Long id;

    /** 用例ID */
    private Long caseId;

    /** 环境，DEV/SIT */
    private String env;

    /** SQL脚本内容 */
    private String script;

    /** 输入参数，json格式 */
    private String inputParam;

    /** 输出参数，json格式 */
    private String outputParam;

    /** 执行次数 */
    private Integer runTimes;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
