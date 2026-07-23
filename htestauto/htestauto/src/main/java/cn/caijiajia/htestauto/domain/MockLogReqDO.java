package cn.caijiajia.htestauto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class MockLogReqDO {
    private String url;
    private String method;
    private Map<String,String> header;
    private Map<String,String> params;
    private String body;

}
