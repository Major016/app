package cn.caijiajia.htestauto.common.req;

import lombok.Builder;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/12/2 14:32
 **/
@Data
public class BatchQueryCaseDataReq extends PageBaseQuery{

    /** 参数key*/
    private String paramKey;

    /** 用例Id*/
    private Long caseId;

    /** 当前用户*/
    private String owner;

}
