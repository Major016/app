package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/29 11:40
 */
@Data
public class ConfKeyword {

    @Id
    private Long id;

    private String name;

    private String functionName;

    private Integer type;

    private Integer status;

    private String engine;

    private String key;

    private String description;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String codeDetail;

    private String scriptType;
}
