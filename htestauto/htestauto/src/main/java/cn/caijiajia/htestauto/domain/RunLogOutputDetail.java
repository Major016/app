package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class RunLogOutputDetail {

    @Id
    private Long id;


    private Long runLogDetailId;


    private Long runLogId;


    private Long relationId;


    private Integer type;


    private String cloudKey;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;


    private String name;

}