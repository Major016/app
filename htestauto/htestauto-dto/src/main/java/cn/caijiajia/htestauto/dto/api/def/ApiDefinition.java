package cn.caijiajia.htestauto.dto.api.def;

import cn.caijiajia.htestauto.dto.api.ApiBase;
import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/27
 */
@Data
public class ApiDefinition extends ApiBase {

    private String apiMd5;

    private ApiRequest request;

    private List<ApiResp> response;
}
