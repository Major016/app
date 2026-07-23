package cn.caijiajia.htestauto.dto.enums;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/28
 * 用例执行步骤
 */
public enum RunStepEnum {

    PRE_ACTION(1, "前置动作"),
    BUILD_CASE(2, "用例编译"),
    BUILD_REQUEST(3, "请求组装"),
    NETWORK(4, "通讯收发"),
    PARSE_RESP(5, "应答解析"),
    BUILD_ENTITY(8, "脚本编译"),
    ENTITY_ASSEMBLE(9, "脚本组装"),
    ENTITY_RUN(10, "脚本执行"),
    HANDLE_ASSERT(6, "断言处理"),
    POST_ACTION(7, "后置动作"),
    COVERAGE_COLLECT(11, "覆盖率收集"),
    ;

    RunStepEnum(Integer code, String name) {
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

    public static List<RunStepEnum> getAllType() {
        RunStepEnum[] values = RunStepEnum.values();
        List<RunStepEnum> result = new ArrayList<>(Arrays.asList(values));
        //return result.stream().sorted(Comparator.comparing(RunStepEnum::getCode)).collect(Collectors.toList());
        return result;
    }
}
