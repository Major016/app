package cn.caijiajia.htestauto.common.req;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author chenxiao
 * @date 2024/3/4
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class QueryApiListReq extends PageBaseQuery{

    private String context;

    private String apiName;

    private String url;

    private String apiId;
}
