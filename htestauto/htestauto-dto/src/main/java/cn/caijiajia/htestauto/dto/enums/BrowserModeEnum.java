package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/19 16:12
 **/

@Getter
public enum BrowserModeEnum {

    PRIVATE("独占模式"),
    REUSE("复用模式"),
   ;

    private String desc;

    BrowserModeEnum(String desc) {
        this.desc = desc;
    }
}
