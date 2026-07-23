package cn.caijiajia.htestauto.appdto;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@Data
public class TaskInfoDTO {

    private String id;

    private String flowId;

    private String flowNumber;

    private String flowName;

    private String sprintName;

    private String name;

    private String type;

    private String typeName;

    private String status;

    private String actor;

    private String createUser;

    /** 任务更新人 */
    private String updateUser;

    private String description;

    private Long plannedStartTime;

    private Long plannedEndTime;

    private Float plannedManhour;

    private Float actualManhour;

    private Long createTime;

    private Long updateTime;

    private Long number;

    private String org;

    private String tags;
}
