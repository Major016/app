package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestengine.domain.CaseDataAssert;
import lombok.Data;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author chenxiao
 * @date 2024/4/1
 */
@Data
public class ApiResponseWithRunInfo {

    /** http状态码 */
    private Integer httpCode;

    /** response header */
    private Map<String, String> responseHeaders = Collections.emptyMap();

    /** response text */
    private String respText = "";

    /** request text */
    private String repText = "";

    private Long caseId;

    private Long runLogId;

    private String env;

    /**
     * 需要自动生成用例的ID
     */
    private Long generateId;

    /** 接口信息 */
    private ApiDefinition apiDefinition;

    /** 传值和检查点 */
    private List<CaseDataAssert> passAndCheckList;

}
