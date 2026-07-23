package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@Data
public class QueryConfDatasourceReq extends PageBaseQuery {

    private String name;

    private String app;

    private List<String> typeList;

    private List<Integer> statusList;

    private String createUser;

    private String updateUser;
}
