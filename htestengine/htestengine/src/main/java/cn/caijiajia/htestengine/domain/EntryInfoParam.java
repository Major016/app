package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
public class EntryInfoParam {

    @Id
    private Long id;

    /** 请求入口ID */
    private Long entryId;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum
     * */
    private String type;

    /** 参数名 */
    private String name;

    /** 参数值，json格式
     * 例如：{"DEV": "abc", "SIT": "qaz"}
     * */
    private String value;

    /** 是否参数化，1-是；0-否 */
    private Integer parameterized;

    /** 描述 */
    private String description;

    /** 生成唯一参数key */
    private String paramKey;

    /** 创建人 */
    private String createdBy;

    /** 更新人 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
