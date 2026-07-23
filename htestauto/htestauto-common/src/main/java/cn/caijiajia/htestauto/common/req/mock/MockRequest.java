package cn.caijiajia.htestauto.common.req.mock;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import okhttp3.RequestBody;

import java.util.Collection;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MockRequest {

    private String context;

    /**
     * 请求参数
     */
    private Map<String, String[]> parameterMap;

    /**
     * 请求头信息
     */
    private Map<String, Collection<String>> headers;

    /**
     * requestBody
     * 只有当请求方式是POST/PUT且Content-Type为json时，才有requestBody
     */
    private String requestBody;

    /**
     * requestBodyRaw
     * 需要写回到requestBody
     */
    private RequestBody requestBodyRaw;

    /**
     * 请求url，不包含?后面的参数内容
     */
    private String clearUrl;


    /**
     * 请求的原始url
     */
    private String url;

    /**
     * GET/POST/PUT/DELETE
     */
    private String method;

    /**
     * 环境
     */
    private String env;

    /**
     * 调用应用/请求应用
     */
    private String appName;

}
