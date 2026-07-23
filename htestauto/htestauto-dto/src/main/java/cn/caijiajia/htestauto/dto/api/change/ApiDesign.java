package cn.caijiajia.htestauto.dto.api.change;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/8 11:32
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiDesign {
    private Long id;
    private String context;
    private String method;
    private String url;
    private String apiId;
    private String apiMd5;
    private String apiStatus;
    private String apiVersion;
    private String preVersion;
    private String taskNo;
    private String designType;
    private String operationId;
    private String headers;
    private String cookies;
    private String paths;
    private String query;
    private String reqBody;
    private String respHeaders;
    private String responses;
    private String createdBy;
    private String updatedBy;
    private LocalDateTime createdAt;

    private String drNo;
    private String reqNo;
}
