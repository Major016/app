package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestengine.dto.redis.CaseActionBasicParam;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/14
 */
@Data
public class CaseActionHandleResult {

    /** 执行记录ID */
    private Long runLogId;

    /** 前置动作ID */
    private Long actionId;

    /** 前置动作执行结果数据, sql返回多条，默认取第一条 */

    private List<CaseActionBasicParam> inputParam;

    private List<CaseActionBasicParam> outputParam;

    /** 前置动作执行是否成功 */
    private boolean status = false;
}
