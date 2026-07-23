package cn.caijiajia.htestauto.common.resp;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/12 17:39
 **/
@Data
public class ModuleDetailResp {

    private Long id;

    /** 函数名,唯一 */
    private String functionName;

    /** 1-系统内置;2-自定义 */
    private String type;

    /** 1-系统内置;2-自定义 */
    private String codeType;

    /** 函数功能说明 */
    private String name;

    private String description;

    /** 详细代码 */
    private String codeDetail;

    /** 参数个数 */
    private Integer paramNum;

    /** 状态。1-有效,0-无效 */
    private Integer status;

    private String createdBy;

    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    //函数组列表
    private String functionList;

    /** 负责人 */
    private String owner;

    /** 负责组 */
    private String org;

    private String engine;

    /** 是否可编辑 */
    private Integer editable=0;
}
