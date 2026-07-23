package cn.caijiajia.htestauto.dto.enums;


/**
 * @author chenxiao
 * @date 2024/3/5
 * 用例数据中参数的来源
 */
public enum CaseDataSourceEnum {

    API(1, "来源于接口(模板)本身"),
    ENTRY(2, "来源于请求入口"),
    ;

    CaseDataSourceEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    private Integer code;
    private String description;

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
