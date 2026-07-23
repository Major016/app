package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class StandardMockApplication {
    /**
     * 主键ID
     */
    @Id
    private Long id;
    /**
     * 项目名，标题
     */
    private String name;
    /**
     * 应用名
     */
    private String appName;
    /**
     * 别名
     */
    private String alias;
    /**
     * 环境标签,例如: DEV,SIT
     */
    private String env;
    /**
     * mock开关：1-开启，0-关闭
     */
    private Integer switchFlag;
    /**
     * 是否删除
     */
    private Integer isDel;
    /**
     * 来源，0:应用中心|1:其他
     */
    private Integer source;
    /**
     * 描述
     */
    private String description;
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