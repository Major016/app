package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
@Table(name = "conf_function")
public class ConfFunctionDO {

    @Id
    private Long id;

    /** 函数名,唯一 */
    private String functionName;

    /** 1-系统内置;2-自定义 */
    private String type;

    /** 语言类型，python/java */
    private String codeType;

    /** 函数功能说明 */
    private String name;

    private String description;

    /** 详细代码 */
    private String codeDetail;

    /** 参数个数 */
    private Integer paramNum;

    /** 状态。1-有效,0-无效 */
    private Integer status;

    private String createdBy;

    private String updatedBy;

    private String functionList;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

}
