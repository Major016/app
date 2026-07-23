package cn.caijiajia.htestauto.dto.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/22 16:53
 */
public enum CaseSetRunStatusEnum {

    PREPARE(0, "待处理", "PREPARE"),
    RUNNING(1, "运行中", "RUNNING"),
    SUCCESS(2, "成功", "SUCCESS"),
    FAIL(3, "失败", "FAIL"),
    UNPLACED(4, "未配置", "UNPLACED"),
    ;

    private Integer code;
    private String name;
    private String description;
    
    CaseSetRunStatusEnum(Integer code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static String getDescriptionByCode(Integer code) {
        for (CaseSetRunStatusEnum caseSetRunStatusEnum : CaseSetRunStatusEnum.values()) {
            if (caseSetRunStatusEnum.getCode().equals(code)) {
                return caseSetRunStatusEnum.getDescription();
            }
        }
        return null;
    }
    
    public static boolean contains(Integer code) {
        for (CaseSetRunStatusEnum caseSetRunStatusEnum : CaseSetRunStatusEnum.values()) {
            if (caseSetRunStatusEnum.getCode().equals(code)) {
                return true;
            }
        }
        return false;
    }

    public static List<Integer> runDoneStatus() {
        List<Integer> runDoneList = new ArrayList<>(2);
        runDoneList.add(SUCCESS.getCode());
        runDoneList.add(FAIL.getCode());
        return runDoneList;
    }
}
