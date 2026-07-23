package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@Data
public class QueryConfVariableReq extends PageBaseQuery {

    /** 变量名称 */
    private String name;

    /** 功能 */
    private String functionName;

    /** 类型 */
    private List<Integer> typeList;

    /** 性质 */
    private List<Integer> natureList;

    /** 状态 */
    private List<Integer> statusList;

    /** 创建人中文名 */
    private List<String> createUserList;

    /** 更新人中文名 */
    private String updatedBy;
}
