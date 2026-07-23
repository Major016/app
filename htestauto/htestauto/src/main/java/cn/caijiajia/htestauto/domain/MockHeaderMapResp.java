package cn.caijiajia.htestauto.domain;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MockHeaderMapResp {
    private String replyMsg;
    private HttpStatus statusCode;
    private String header;
}
