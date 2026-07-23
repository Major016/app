package cn.caijiajia.htestauto.domain;

import lombok.Data;
import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class TestSectionStep {

    @Id
    private Long id;


    private Long sectionId;

    private String name;


    private Integer status;


    private String key;

    private Integer type;

    private String keyword;

    private Long keywordId;


    private Integer sort;


    private String description;


    private String createdBy;


    private String updatedBy;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;


    private String codeDetail;

    private Integer assertType;
}