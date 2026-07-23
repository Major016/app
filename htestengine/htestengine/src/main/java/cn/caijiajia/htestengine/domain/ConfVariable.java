package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
public class ConfVariable {

    @Id
    private Long id;

    /** 变量名 */
    private String name;

    /** 功能名 */
    private String functionName;

    /** 性质，0-内置, 1-自定义 */
    private Integer nature;

    /** 类型，0-字符型, 1-枚举型, 2-文件型
     * @see cn.caijiajia.htestauto.dto.enums.ConfVariableTypeEnum
     * */
    private Integer type;

    /** 是否有效，1-有效；0-无效 */
    private Integer status;

    private String value;

    private String file;

    private String description;

    private String createdBy;

    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
