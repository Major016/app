package cn.caijiajia.htestauto.common.vo.detail;

import cn.caijiajia.htestauto.common.vo.CasePassAssertInfoVO;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/12
 */
@Data
public class CasePassCheckLogDetailVO extends CasePassAssertInfoVO {

    /** 执行状态
     * @see cn.caijiajia.htestauto.dto.enums.RunStatusEnum
     * */
    private Integer runStatus;

    /** 实际值 */
    private String actualValue;
}
