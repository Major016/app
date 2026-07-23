package cn.caijiajia.htestauto.dto.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
public enum RunStatusEnum {

    //1-未执行, 2-排队中, 3-执行中, 4-执行成功, 5-执行失败
    NOT_RUN(1, "未执行"),
    WAIT(2, "排队中"),
    RUNNING(3, "执行中"),
    SUCCESS(4, "成功"),
    FAILED(5, "失败"),
    START(6, "开始执行"),
    END(7, "执行结束"),
    ;

    RunStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    private Integer code;
    private String desc;

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static List<Integer> getRunDoneStatusList() {
        List<Integer> result = new ArrayList<>(2);
        result.add(SUCCESS.getCode());
        result.add(FAILED.getCode());
        return result;
    }
    //根据name获取枚举
    public static RunStatusEnum getByName(String name) {
        for (RunStatusEnum statusEnum : RunStatusEnum.values()) {
            if (statusEnum.name().equalsIgnoreCase(name)) {
                return statusEnum;
            }
        }
        return null;
    }

}
