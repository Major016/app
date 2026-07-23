package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
public class CaseSetInfo {

    @Id
    private Long id;

    private String name;

    private String env;

    private Integer runMode;

    private String app;

    private String cronExpress;

    private Long nextRunTime;

    private Integer status;

    private String owner;

    private String org;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
