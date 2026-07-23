package cn.caijiajia.htestengine.common.vo;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/2/18 18:56
 **/
@Data
public class HtestdemoConfigVO {

    /** 获取覆盖率接口 */

    // 请求路径
    private String path;

    // 请求方法
    private String method;

    /**
     * 最大超时时间
     */
    private Integer maxTimeout;

    /**
     * 间隔时间
     */
    private Integer intervalTime;
}
