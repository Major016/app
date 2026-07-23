package cn.caijiajia.htestauto.enums;

/**
 * @author fengli
 * @date 2024/5/13
 */
public enum OperateTypeEnum {

    ADD(1, "新增"),
    DELETE(2, "删除"),
    ;

    private Integer code;

    private String description;

    OperateTypeEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }


    public String getDescription() {
        return description;
    }
}
