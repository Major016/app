package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
public enum CaseAssertTypeEnum {

    PASS(1, "传值"),
    CHECK(2, "检查点")
    ;

    CaseAssertTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private Integer code;
    private String name;

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static CaseAssertTypeEnum getByCode(Integer code) {
        if (CaseAssertTypeEnum.PASS.code.equals(code)) {
            return CaseAssertTypeEnum.PASS;
        }
        return CaseAssertTypeEnum.CHECK;
    }
}
