package cn.caijiajia.htestengine.dto;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/10
 */
@Data
public class CaseActionHandleResultFlag {

    /** 是否存在前后置动作 */
    private boolean hasAction = true;

    /** 前后置动作的执行结果 */
    private List<CaseActionHandleResult> actionHandleResultList = Collections.emptyList();
}
