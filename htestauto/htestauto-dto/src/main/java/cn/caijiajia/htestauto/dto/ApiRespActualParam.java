package cn.caijiajia.htestauto.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 15:48
 *
 * 接口响应json，根据接口定义中resp的定义，映射为如下格式
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiRespActualParam extends MockRespDataVO{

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
