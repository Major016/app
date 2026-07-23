package cn.caijiajia.htestengine.dto.redis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/3/31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseActionBasicParam {

    /** 参数名 */
    private String paramName;

    /** 参数值 */
    private String paramValue;

    /** 计算出的参数实际值 */
    private String actualValue;
}
