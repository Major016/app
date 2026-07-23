package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/6/25 17:18
 **/
@Getter
public enum MockChangeTypeEnum {

    RULE("策略规则"),
    RESP("响应参数"),
    ;

    private String desc;

    MockChangeTypeEnum(String desc) {
        this.desc = desc;
    }
}
