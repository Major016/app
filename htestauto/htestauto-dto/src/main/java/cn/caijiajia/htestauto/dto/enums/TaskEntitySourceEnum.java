package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/20 15:10
 **/
@Getter
public enum TaskEntitySourceEnum {
    NEW(1, "新增"),
    REUSE(2, "复用"),
    COPY(3, "复制"),
    ;

    private Integer code;
    private String name;

    TaskEntitySourceEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }
}
