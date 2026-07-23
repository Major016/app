package cn.caijiajia.htestauto.domain;

import io.swagger.models.auth.In;
import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/26 20:00
 */

@Data
public class CaseSetDetailCaseInfoDo extends CaseInfoDO{

    /**
     * 是否启用
     */
    private Integer enable;

    /**
     * 用例集-用例关联ID
     */
    private Long caseSetDetailId;

}
