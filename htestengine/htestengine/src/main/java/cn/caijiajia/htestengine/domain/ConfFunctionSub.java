package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class ConfFunctionSub {

    @Id
    private Long id;

    private Long parentId;

    /** 函数名,唯一  */
    private String functionName;

    /** 函数功能说明 */
    private String name;

    /** 状态。1-启用,0-停用 */
    private Integer status;

    /** 参数个数 */
    private Integer paramNum;

    /** 参数列表 */
    private String paramList;

    /** 代码的import */
    private String header;

    private String title;

    private String codeDetail;

    /** 函数功能描述 */
    private String description;

    /** 负责人 */
    private String owner;

    /** 负责组 */
    private String org;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}