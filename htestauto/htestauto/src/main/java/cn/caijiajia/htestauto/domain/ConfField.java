package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;
import java.util.Date;

@Data
public class ConfField {

    @Id
    private Long id;

    private Integer source;

    private Long sourceId;

    private String key;

    private String name;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String value;

    private String description;
}