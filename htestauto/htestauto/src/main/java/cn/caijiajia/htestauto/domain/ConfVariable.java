package cn.caijiajia.htestauto.domain;

import cn.caijiajia.htestauto.dto.enums.ConfVariableTypeEnum;
import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/2/26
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

    /** 类型
     * @see ConfVariableTypeEnum
     * */
    private Integer type;
    private Integer status;
    private String value;
    private String file;
    private String description;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
