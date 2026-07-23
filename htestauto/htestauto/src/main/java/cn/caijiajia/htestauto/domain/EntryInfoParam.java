package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
public class EntryInfoParam {

    @Id
    private Long id;

    /** 请求入口 */
    private Long entryId;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum
     * */
    private String type;

    /** 参数名称 */
    private String name;

    /** 参数值，json格式
     * 例如：{"DEV": "abc", "SIT": "qaz"}
     * */
    private String value;

    /** 是否参数化 */
    private Integer parameterized;

    private String description;

    /** 新增时生成的唯一key */
    private String paramKey;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
