package cn.caijiajia.htestengine.dto;

import lombok.Data;
import okhttp3.Request;

import java.util.Map;

/**
 * @author chenxiao
 * @date 2024/3/31
 */
@Data
public class ApiRequestInfo {

    private Long runLogId;

    private Long caseId;

    private String env;

    private String host;

    private String path;

    private String method;

    private Map<String, String> header;

    private Map<String, String> query;

    private String reqBody;

    private Request request;
}
