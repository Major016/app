package cn.caijiajia.htestauto.dto;

import cn.caijiajia.htestauto.dto.api.DiffVo;
import cn.caijiajia.htestauto.dto.api.EnumInfo;
import cn.caijiajia.htestauto.dto.api.OpType;
import lombok.Data;

import java.util.List;
import java.util.Objects;

/**
 * @author chenxiao
 * @date 2024/3/18
 */
@Data
public class CaseDataVO extends MockRespDataVO {

    /** 用例ID */
    private Long caseId;

    /** 参数key */
    private String paramKey;

    /** 参数值 */
    private String paramValue;

    /** 父节点key */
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

    private Boolean isRoot = false;
    private Boolean isItems = false;

    private List<CaseDataVO> children;

    //--------补充如下字段--------
    /** 参数位置*/
    private String in;
    /** 是否唯一*/
    private Boolean uniqued;
    /** 是否弃用*/
    private Boolean deprecated;
    /** 格式*/
    private String format;
    /** 最小值*/
    private Integer minValue;
    /** 最大值*/
    private Integer maxValue;
    /** 精度/倍数*/
    private Double multipleOf;
    /** 正则表达式*/
    private String pattern;
    /** mock规则*/
    private String mock;
    /** 枚举值*/
    private List<EnumInfo> enums;
    /** 是个引用*/
    private String ref;
    /** 引用模型的唯一标示 */
    private String modelKey;
    /** 操作类型 */
    private OpType op;
    /** 变更详情 */
    private List<DiffVo> diffList;

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CaseDataVO)) {
            return false;
        }
        return this.hashCode() == obj.hashCode();
    }

    @Override
    public int hashCode() {
        return Objects.hash(String.format("%s_%s_%s_%s_%s", caseId, env, name, paramKey, paramSeq));
    }

}
