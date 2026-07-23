package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
@Data
public class ConfDatasourceVO {

    private Long id;

    /** 数据库名 */
    private String name;

    /** 应用 */
    private String app;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.DatasourceTypeEum
     * */
    private String type;

    /** 状态，1-有效；0-无效 */
    private Integer status;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 连接信息 */
    private List<DatasourceConnectVO> connectList;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

}
