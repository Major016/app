package cn.caijiajia.htestauto.dto.contant;

/**
 * @author chenxiao
 * @date 2024/3/8
 */
public class RedisKeyConstant {

    private RedisKeyConstant() {}

    /** redis key公共前缀 */
    public static final String REDIS_KEY_PREFIX = "htest_";

    /** engine启动时注册的redis hash key */
    public static final String ENGINE_REGISTER_KEY = "engine_register_task";
    public static final String ENGINE_WEB_REGISTER_KEY = "engine_web_register_task";

    /** 用例排队到redis对应的redisKey */
    public static final String TASK_WAIT_KEY = "engine_wait_task";

    /** 没有agent资源的web用例*/
    public static final String TASK_WEB_WAIT_KEY = "engine_web_wait_task";

    /** 用例中间数据过期时间，1h */
    public static final long ONE_HOUR_SECOND = 3600L;
}
