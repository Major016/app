package cn.caijiajia.htestauto.dto;

import cn.caijiajia.htestauto.dto.api.DiffVo;
import cn.caijiajia.htestauto.dto.api.OpType;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/17
 */
@Data
public class CaseDataWithActualVO extends MockRespDataVO{

    /** 用例ID */
    private Long caseId;

    /** 参数key */
    private String paramKey;

    /** 参数值 */
    private String paramValue;

    private String parentKey;

    /** 时间戳 */
    private Long paramSeq;

    /** 参数名 */
    private String name;

    /** 参数类型 */
    private String type;

    /** 值的类型
     * 1-常值
     * 2-复合型
     * 3-数据库用例
     * */
    private Integer valueType;

    /** 参数值详情 */
    private ValueDetailDTO valueDetail;

    /** 环境 */
    private String env;

    /** 变更类型 */
    private String opType;

    /** 默认值 */
    private Object defaultValue;

    /** 示例值 */
    private Object example;

    /** 参数描述 */
    private String description;

    /** 是否必填 */
    private Object required;

    /** 标记参数来源，前端使用，对后端代码无意义
     * @see cn.caijiajia.htestauto.dto.enums.PassValueFromTypeEnum
     * */
    private Integer fromType;

    /** 参数的实际值 */
    private Object actualValue;

    /** 操作类型 */
    private OpType op;
    /** 变更详情 */
    private List<DiffVo> diffList;

    private Boolean isRoot = false;
    private Boolean isItems = false;

    private List<CaseDataWithActualVO> children;
}
