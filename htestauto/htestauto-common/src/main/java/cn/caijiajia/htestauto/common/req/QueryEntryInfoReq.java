package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
public class QueryEntryInfoReq extends PageBaseQuery{

    private String name;

    private String app;

    private List<Integer> statusList;

    private List<Integer> typeList;

    private String createUser;

    private String updatedBy;
}
