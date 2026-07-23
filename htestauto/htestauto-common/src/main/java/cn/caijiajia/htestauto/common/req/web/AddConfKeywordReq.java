package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/23 14:16
 **/

@Data
public class AddConfKeywordReq {

    /** 关键字，例如：getUuid */
    private String name;

    /** 功能名，例如：获取UUID */
    private String functionName;

    /** 关键字类型：0-方法、1-框架 */
    private Integer type;

    /**引擎-selenium,playwright */
    private String engine;

    /** 实现代码 */
    private String codeDetail;

    /** 描述 */
    private String description;

    /** 脚本类型 */
    private String scriptType;

    /** 负责人 */
    private String owner;
}
