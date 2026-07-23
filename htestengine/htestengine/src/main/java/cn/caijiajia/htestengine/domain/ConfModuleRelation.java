package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/18 10:15
 **/
@Data
public class ConfModuleRelation {


    @Id
    private Long id;

    /**
     * 调用方式：0:函数|1:关键字|2:自定义脚本步骤
     */
    private Integer callerType;

    /**
     * 调用方ID
     */
    private Long callerId;

    /**
     * 被调模块ID
     */
    private Long moduleId;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;












}
