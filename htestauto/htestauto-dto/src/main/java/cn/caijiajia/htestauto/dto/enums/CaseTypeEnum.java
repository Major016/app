package cn.caijiajia.htestauto.dto.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/20
 */
public enum CaseTypeEnum {

    SINGLE(1, "单用例"),
    FLOW(2, "流程用例"),
    SUB(3, "子用例"),
    ;

    private Integer code;
    private String name;

    CaseTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static List<Integer> typeWithOutSub() {
        List<Integer> result = new ArrayList<>();
        result.add(SINGLE.code);
        result.add(FLOW.code);
        return result;
    }
}
