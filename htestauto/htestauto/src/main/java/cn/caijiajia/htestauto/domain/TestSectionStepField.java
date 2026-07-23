package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class TestSectionStepField {

    @Id
    private Long id;


    private Long stepId;


    private Long fieldId;

    private Integer parameterized;


    private String value;


    private String description;


    private String createdBy;


    private String updatedBy;


    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String extra;

}