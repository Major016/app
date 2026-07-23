package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class StandardMockRuleResp {
    /**
     * 主键ID
     */
    @Id
    private Long id;
    /**
     * 场景ID
     */
    private Long sceneId;
    /**
     * 原始响应
     */
    private String header;
    /**
     * 解析后的响应
     */
    private String body;
    /**
     * 描述
     */
    private String description;
    /**
     * 是否删除：0-不删除，1-删除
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
}