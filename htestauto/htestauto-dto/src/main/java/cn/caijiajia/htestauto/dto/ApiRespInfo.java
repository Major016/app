package cn.caijiajia.htestauto.dto;

import lombok.Data;

import java.util.Collections;
import java.util.Map;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/26 17:09
 **/

@Data
public class ApiRespInfo {

    private Long sceneId;

    /** http状态码 */
    private Integer httpCode;

    /** response header */
    private Map<String, String> respHeaders = Collections.emptyMap();

    /** response text */
    private String respText;




}
