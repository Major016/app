package cn.caijiajia.htestauto.domain;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MockResp {
    private String replyMsg;
    private HttpStatus statusCode;
    private MultiValueMap<String,String> header;
}
