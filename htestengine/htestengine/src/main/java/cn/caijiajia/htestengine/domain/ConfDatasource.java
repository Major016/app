package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
@Data
public class ConfDatasource {

    @Id
    private Long id;

    private String name;

    private String app;

    /** 数据源类型：mysql、redis、dataphin、polardb、tidb、mangodb */
    private String type;

    /** 数据源状态：1-有效；0-无效 */
    private Integer status;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
