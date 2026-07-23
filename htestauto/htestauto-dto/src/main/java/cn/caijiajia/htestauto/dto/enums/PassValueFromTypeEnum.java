package cn.caijiajia.htestauto.dto.enums;

import java.util.HashSet;
import java.util.Set;

/**
 * @author chenxiao
 * @date 2024/3/27
 * 用例传值中参数来源
 */
public enum PassValueFromTypeEnum {

    CUSTOM(1, "自定义"),
    ENTRY_PARAM(2, "请求入口参数"),
    REQ_HEAD(3, "请求head"),
    REQ_PATH(4, "请求path"),
    REQ_PARAM(5, "请求query"),
    REQ_BODY(6, "请求body"),
    REP_HEAD(7, "应答head"),
    REP_BODY(8, "应答body"),
    REP_CODE(9, "应答code"),

    COMMON_STEP_PARAM(11,"一般步骤参数"),
    PASS_STEP_PARAM(12,"传值步骤参数"),
    CHECK_STEP_PARAM(13,"断言步骤参数"),
    ;

    PassValueFromTypeEnum(Integer code, String name) {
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

    public static Set<Integer> reqTypes() {
        Set<Integer> result = new HashSet<>();
        result.add(REQ_HEAD.code);
        result.add(REQ_PATH.code);
        result.add(REQ_PARAM.code);
        result.add(REQ_BODY.code);
        return result;
    }
    public static Set<Integer> stepParamTypes() {
        Set<Integer> result = new HashSet<>();
        result.add(COMMON_STEP_PARAM.code);
        result.add(PASS_STEP_PARAM.code);
        result.add(CHECK_STEP_PARAM.code);
        return result;
    }
}
