package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.common.vo.EntryParamValue;
import cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/4/20 20:32
 */
@Data
public class AddEntryParamReq {

    /** 执行入口ID */
    private Long entryId;

    /**  类型
     * @see EntryParamTypeEnum
     */
    private String type;

    /** 参数名 */
    private String name;

    /** 各个环境设置的参数值 */
    private List<EntryParamValue> envValues = Collections.emptyList();

    /** 是否参数化：0-否,1-是 */
    private Integer parameterized;

}
