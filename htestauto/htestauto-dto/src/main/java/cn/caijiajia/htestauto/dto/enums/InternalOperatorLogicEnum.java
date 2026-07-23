package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/4/3
 * 检查点中，内置的运算符
 */
public enum InternalOperatorLogicEnum {

    EQUAL("=", "等于", "判断2个值是否相等"),
    NOT_EQUAL("!=", "不等于", "判断2个值是否不相等"),
    GREAT_THEN(">", "大于", "实际值>预期值"),
    LESS_THEN("<", "小于", "实际值<预期值"),
    GREAT_EQUAL_THEN(">=", "大于等于", "实际值>=预期值"),
    LESS_EQUAL_THEN("<=", "小于等于", "实际值<=预期值"),
    CONTAINS("contains", "包含", "实际值包含预期值"),
    NOT_CONTAINS("not contains", "不包含", "实际值不包含预期值"),
    IN("in", "在...中", "实际值在预期值中"),
    NOT_IN("not in", "不在...中", "实际值不在预期值中"),
    STARTS_WITH("starts with", "以...开头", "实际值以预期值开头"),
    NOT_STARTS_WITH("not starts with", "不以...开头", "实际值不以预期值开头"),
    ENDS_WITH("ends with", "以...结尾", "实际值以预期值结尾"),
    NOT_ENDS_WITH("not ends with", "不以...结尾", "实际值不以预期值结尾"),
    REGEX("regex", "正则匹配", "实际值正则匹配预期值"),
    NOT_REGEX("not regex", "正则不匹配", "实际值正则不匹配预期值")
    ;

    InternalOperatorLogicEnum(String symbol, String name, String description) {
        this.symbol = symbol;
        this.name = name;
        this.description = description;
    }

    private String symbol;

    private String name;
    private String description;

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    /** 根据名称查询 */
    public static InternalOperatorLogicEnum getByName(String name) {
        InternalOperatorLogicEnum[] values = InternalOperatorLogicEnum.values();
        for (InternalOperatorLogicEnum value : values) {
            if (value.getName().equals(name)) {
                return value;
            }
        }
        return EQUAL;
    }


}
