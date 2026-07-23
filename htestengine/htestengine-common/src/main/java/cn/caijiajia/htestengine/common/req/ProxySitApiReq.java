package cn.caijiajia.htestengine.common.req;

import lombok.Data;

import java.util.Map;

/**
 * @author chenxiao
 * @date 2024/4/19
 */
@Data
public class ProxySitApiReq {

    private String host;

    private String path;

    private String method;

    private Map<String, String> headers;

    private Map<String, String> queryParam;

    private String body;
}
