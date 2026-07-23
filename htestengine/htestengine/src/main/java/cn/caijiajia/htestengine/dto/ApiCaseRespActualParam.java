package cn.caijiajia.htestengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/4/7
 * 接口响应json，根据接口定义中resp的定义，映射为如下格式
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiCaseRespActualParam {

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env;

    /** 参数key */
    private String paramKey;

    /** 时间戳 */
    private Long paramSeq;

    /** 参数名 */
    private String paramName;

    /** 实际值 */
    private Object actualValue;
}
