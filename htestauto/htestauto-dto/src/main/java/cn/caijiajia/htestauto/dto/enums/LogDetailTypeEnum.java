package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/3/15
 * 执行数据类型
 */
public enum LogDetailTypeEnum {

    REQ_PARAM(1, "请求参数"),
    REQ_BYTE(2, "请求报文"),
    REQ_FILE(3, "请求文件"),
    REP_PARAM(4, "应答参数"),
    REP_BYTE(5, "应答报文"),
    REP_FILE(6, "应答文件"),
    PRE_ACTION(7, "前置动作"),
    POST_ACTION(8, "后置动作"),
    PASS_VALUE(9, "传值"),
    CHECK_VALUE(10, "检查点"),
    ASSERT(11, "断言"),

    API_COVERAGE_DATA(12, "接口覆盖率数据"),

    API_BASE_INFO(21, "接口基本信息"),
    API_REQ_PARAM(22,"接口请求参数定义"),
    API_REP_PARAM(23,"接口应答参数定义"),

    ENTRY_INFO(24, "请求入口信息"),

    CASE_INFO(25, "用例信息"),
    API_INFO(26, "接口信息"),

    STEP_RUN_RESULT(30, "步骤执行结果"),
    TMPL_BASIC_INFO(31, "模板基本信息"),
    TMPL_CONTENT_INFO(32, "模板内容"),
    TMPL_PARAM_INFO(33, "模板参数"),
    TMPL_SCRIPT_INFO(34, "模板脚本信息")
    ;

    private Integer code;
    private String name;

    LogDetailTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
