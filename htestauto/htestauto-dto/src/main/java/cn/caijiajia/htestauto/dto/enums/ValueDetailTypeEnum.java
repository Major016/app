package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/5
 */
public enum ValueDetailTypeEnum {

    CONSTANT(1, "常量", "固定值","Aa"),
    VAR(2, "变量", "conf_variable中全局变量", "Vr"),
    FUNCTION(3, "函数", "conf_function中函数", "Fx"),
    DB(4, "数据源", "数据源", "Ds"),
    CASE_TV(5, "用例传值", "用例传值", "Tv"),
    PRE_ACTION(6, "前置动作", "前置动作", "Pr"),
    REQ_PARAM(7, "请求参数", "请求参数", "Rq"),
    REP_PARAM(8, "应答参数", "应答参数", "Rp"),
    TEMP_PARAM(9, "模板参数", "模板参数", "Tl"),

    ;

    private Integer code;
    private String name;
    private String description;
    private String alias;

    ValueDetailTypeEnum(Integer code, String name, String description, String alias) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.alias = alias;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getAlias() {
        return alias;
    }

    public static ValueDetailTypeEnum getByAlias(String alias) {
        ValueDetailTypeEnum[] values = ValueDetailTypeEnum.values();
        for (ValueDetailTypeEnum value : values) {
            if (value.alias.equals(alias)) {
                return value;
            }
        }
        return VAR;
    }
}
