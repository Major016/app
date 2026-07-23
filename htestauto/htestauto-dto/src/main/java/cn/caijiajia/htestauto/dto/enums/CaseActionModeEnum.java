package cn.caijiajia.htestauto.dto.enums;

import lombok.Data;
import lombok.Getter;

/**
 * @Author hanmei
 * @Description 用例前后置动作数据表：type 类型
 * @Date 2024/7/10 17:54
 **/
@Getter
public enum CaseActionModeEnum {
    DB(1, "数据源"),
    DB_SERVICE(2, "数据服务"),
    FUNCTION(3, "函数")
    ;
    private Integer code;
    private String name;

    CaseActionModeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
