package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ApiInfo extends ApiBase {

    /**
     * context+method+url
     */
    private String apiMd5;

    /**
     * 请求头
     */
    private List<HeaderParameter> headers;
    /**
     * cookies
     */
    private List<CookieParameter> cookies;
    /**
     * 路径参数
     */
    private List<PathParameter> paths;
    /**
     * 查询参数
     */
    private List<QueryParameter> query;
    /**
     * 请求体
     */
    private ReqBody reqBody;
    /**
     * 响应头
     */
    private List<HeaderParameter> respHeaders;
    /**
     * 返回响应
     */
    private List<ApiResponse> responses;
}
