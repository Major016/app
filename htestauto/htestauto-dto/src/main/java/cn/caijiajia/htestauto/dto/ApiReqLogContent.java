package cn.caijiajia.htestauto.dto;

import lombok.Data;

import java.util.Map;

/**
 * @author chenxiao
 * @date 2024/3/31
 * run_log_detail中content字段，接口请求报文
 */
@Data
public class ApiReqLogContent {

    private Map<String, String> header;

    private String path;

    private Map<String, String> query;

    /** 示例：http://app.caijj.net/user/info/get?username=zhangsan&active=1 */
    private String url;

    private Object reqBody;
}
