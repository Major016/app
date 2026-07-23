package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/1
 * 新增变量请求
 */
@Data
public class AddConfVariableReq {

    /** 名称 */
    private String name;

    /** 功能 */
    private String functionName;

    /** 性质：0-内置, 1-自定义 */
    private Integer nature;

    /** 类型：0-字符型, 1-枚举型, 2-文件型 */
    private Integer type;

    /** 类型：0-停用, 1-启用 */
    private Integer status;

    /** 变量值 */
    private String value;

    /** 变量值
     * 若type=1,则value使用该字段
     * */
    private List<String> enumValues;

    /** oss文件路径 */
    private String file;

    /** 描述 */
    private String description;
}
