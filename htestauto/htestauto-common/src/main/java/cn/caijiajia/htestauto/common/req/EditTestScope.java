package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/25 14:18
 **/
@Data
public class EditTestScope {

    /** 测试模块ID */
    private String scopeId;

    /** 测试模块名称 */
    private String scopeName;
}
