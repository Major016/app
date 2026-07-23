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
public class MockLogRespDO {
    private Integer statusCode;
    private Map<String,String> header;
    private String body;
}
