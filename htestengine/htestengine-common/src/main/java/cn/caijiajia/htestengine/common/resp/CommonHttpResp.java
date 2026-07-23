package cn.caijiajia.htestengine.common.resp;

import lombok.Data;

import java.util.Map;

/**
 * @author chenxiao
 * @date 2024/4/19
 */
@Data
public class CommonHttpResp {

    /** http状态码 */
    private Integer httpCode;

    /** response head */
    private Map<String, String> responseHeaders;

    /** resp body */
    private String respText;

    /** 异常错误信息 */
    private String exceptionMessage;
}
