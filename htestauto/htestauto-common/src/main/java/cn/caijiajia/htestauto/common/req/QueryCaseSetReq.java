package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@Data
public class QueryCaseSetReq extends PageBaseQuery{

    private String name;

    private String app;

    private String owner;

    private List<String> envList;

    private List<Integer> runModeList;

    private List<Integer> statusList;

    private List<String> createUserList;

    private String updatedBy;
}
