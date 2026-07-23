package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/5/29 15:43
 */
public enum TaskStatusEnum {

    Prepare("Prepare", "待处理"),
    Underway("Underway", "处理中")
    ;

    private String code;
    private String name;

    TaskStatusEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

}
