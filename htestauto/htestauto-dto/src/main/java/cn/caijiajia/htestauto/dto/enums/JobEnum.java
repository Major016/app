package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/5/24 16:36
 */
public enum JobEnum {

    CASE_SET_CRON_JOB("caseSetCronJob", "定时执行执行集JOB-CRON表达式"),
    ;

    private String code;
    private String name;

    JobEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
