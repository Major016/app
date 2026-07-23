package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/13
 */
@Data
public class EntryParamVO {

    /** 主键ID */
    private Long id;

    private String name;

    /** 类型
     * @see cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum
     * */
    private String type;

    /** 是否参数化 */
    private Integer parameterized;

    /** 描述 */
    private String description;

    /** 参数唯一key */
    private String paramKey;

    /** 各个环境设置的参数值 */
    private List<EntryParamValue> envValues = Collections.emptyList();
}
