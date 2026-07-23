package cn.caijiajia.htestauto.domain;

import cn.caijiajia.htestauto.dto.enums.DatasourceTypeEum;
import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@Data
public class ConfDatasource {

    @Id
    private Long id;

    private String name;

    private String app;

    /** 类型
     * @see DatasourceTypeEum
     * */
    private String type;

    /** 1-有效；0-无效 */
    private Integer status;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
