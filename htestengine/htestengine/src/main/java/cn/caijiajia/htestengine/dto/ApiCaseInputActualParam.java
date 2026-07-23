package cn.caijiajia.htestengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/3/31
 * 接口用例编译过程中，每个请求参数计算出的实际值
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiCaseInputActualParam {

    /** 用例ID */
    private Long caseId;

    /** 环境 */
    private String env;

    /** 参数key */
    private String paramKey;

    private Long paramSeq;

    /** 参数名 */
    private String paramName;

    /** 实际值 */
    private Object actualValue;
}
