package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/27 14:47
 */
@Data
public class TaskCaseRunBatchEditVO extends TaskCaseRunVO{

    /**
     * 关联ID
     */
    private List<Long> ids;

}
