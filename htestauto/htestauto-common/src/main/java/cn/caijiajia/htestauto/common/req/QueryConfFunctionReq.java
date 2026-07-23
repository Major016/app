package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/22
 */
@Data
public class QueryConfFunctionReq extends PageBaseQuery {

    /** 函数方法名，例如：getUuid 模块名字 */
    private String functionName;

    /** 函数简单说明，例如：获取UUID  */
    private String name;

    /** 负责人 */
    private String owner;

    /** 负责组 */
    private String org;

    /** 代码类型，例如：python */
    private List<String> codeTypeList;

    /** 执行引擎，例如：selenium、playwright */
    private List<String> engineList;

    /** 函数类型：1-系统内置;2-自定义 */
    private List<String> typeList;

    /** 状态 */
    private List<Integer> statusList;

    /** 创建人 */
    private List<String> createUserList;

    /** 更新人 */
    private String updatedBy;

}
