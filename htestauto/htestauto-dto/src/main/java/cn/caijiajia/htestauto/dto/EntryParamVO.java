package cn.caijiajia.htestauto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/4/16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryParamVO {

    /** 请求入口ID */
    private Long entryId;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum
     * */
    private String type;

    /** 参数名 */
    private String name;

    /** 参数值 */
    private String value;

    /** 是否参数化，1-是；0-否 */
    private Integer parameterized;

    private String description;

    /** 入口中参数唯一key */
    private String paramKey;
}
