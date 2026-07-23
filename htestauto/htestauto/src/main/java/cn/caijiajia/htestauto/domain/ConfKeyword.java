package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;
import java.util.Date;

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

    /** 负责组 */
    private String org;

    /** 负责人 */
    private String owner;

}