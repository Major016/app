package cn.caijiajia.htestengine.dto.execute;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/10
 * 执行用例的最终结果
 */
@Data
public class ExecuteMetaResult {

    /** 是否执行成功 */
    private boolean success = true;

    /** 执行失败的exception信息 */
    private String message;
}
