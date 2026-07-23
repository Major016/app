package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/4/13
 */
@Data
public class EntryInfoVO {

    private Long id;

    private String name;

    /** 类型：1-API测试, 2-API仿真, 3-WEB测试  */
    private Integer type;

    /** 应用 */
    private String app;

    private String assembleAdapter;

    private String protocolAdapter;

    private String parseAdapter;

    private String scriptAdapter;

    private String description;

    /** 1-有效；0-无效 */
    private Integer status;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
