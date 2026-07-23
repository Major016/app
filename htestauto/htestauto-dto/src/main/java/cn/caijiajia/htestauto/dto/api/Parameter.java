package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class Parameter {

    /**
     * 参数唯一值
     */
    private String key;
    /**
     * 参数名称
     */
    private String name;
    /**
     * 参数位置
     */
    private String in;
    /**
     * 是否必填
     */
    private Boolean required = false;
    /**
     * 是否唯一
     */
    private Boolean uniqued;
    /**
     * 是否弃用
     */
    private Boolean deprecated;
    /**
     * 数据类型
     */
    private String type;
    /**
     * 格式
     */
    private String format;
    /**
     * 最小值
     */
    private Integer minValue;
    /**
     * 最大值
     */
    private Integer maxValue;
    /**
     * 精度/倍数
     */
    private Double multipleOf;
    /**
     * 默认值
     */
    private String defaultValue;
    /**
     * 正则表达式
     */
    private String pattern;
    /**
     * mock规则
     */
    private String mock;
    /**
     * 参数描述
     */
    private String description;
    /**
     * 示例
     */
    private String example;
    /**
     * 枚举值
     */
    private List<EnumInfo> enums;

    /**
     * 是个引用
     */
    private String ref;

    /**
     * 操作类型
     */
    private OpType op;
    /**
     * 变更详情
     */
    private List<DiffVo> diffList;
}
