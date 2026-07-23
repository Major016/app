package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/23 18:17
 **/
@Getter
public enum ConfFieldSourceEnum {
    KEYWORD(0,"关键字"),
    FUNCTION(1,"函数"),
    ENTRY(2,"请求入口"),
    ;


    /** 配置表source */
    private Integer source;

    private String desc;

    ConfFieldSourceEnum(Integer source, String desc) {
        this.source = source;
        this.desc = desc;
    }
}
