package cn.caijiajia.htestengine.constant;

/**
 * @author chenxiao
 * @date 2024/3/18
 */
public class RunConstant {

    private RunConstant() {}

    public static final String SUCCESS_CN = "成功";

    /** 前置动作执行结果存储到redis, key的格式pre_action_{flowCaseId}_{actionKey} */
    public static final String ACTION_REDIS_KEY_FORMAT = "pre_action_%s_%s";

    /** 前置动作执行结果存储到redis, key的格式pre_action_{flowCaseId}_{actionKey}_{paramType}_{paramName} */
    /** paramType 1：前置 2：后置*/
    public static final String ACTION_REDIS_KEY_FORMAT_2 = "pre_action_%s_%s_%s_%s";

    /** 请求参数实际值计算结果存储到redis, key的格式req_param_actual_{caseId} */
    public static final String REQ_PARAM_REDIS_KEY_FORMAT = "req_param_actual_%s";

    /** 接口的实际respText和接口定义映射为指定格式，存储到redis, key的格式resp_param_actual_{caseId} */
    public static final String API_RESP_FORMAT_REDIS_KEY_FORMAT = "resp_param_actual_%s";

    /** 用例传值计算结果存储到redis, key的格式{flowCaseId}_{传值名称}
     * 若为子用例，则此处为流程用例ID
     * */
    public static final String CASE_PASS_REDIS_KEY_FORMAT = "transfer_%s_%s";
}
