package cn.caijiajia.htestauto.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class MockReqAndRespDO {
    private MockLogReqDO req;
    private MockLogRespDO resp;
}
