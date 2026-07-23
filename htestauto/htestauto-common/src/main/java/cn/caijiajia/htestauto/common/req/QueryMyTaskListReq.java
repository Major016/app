package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@Data
public class QueryMyTaskListReq extends PageBaseQuery {

    private String number;

    private String name;

    private String tags;

    private List<String> typeList;

    private List<String> statusList;

    /** 计划起止时间，示例： ["2024-02-22", "2024-02-23"] */
    private List<String> plannedStartTime;

    private List<String> plannedHeadTime;

    private List<String> plannedEndTime;

    private List<String> actorList;

    private String actor;

    private String org;
}
