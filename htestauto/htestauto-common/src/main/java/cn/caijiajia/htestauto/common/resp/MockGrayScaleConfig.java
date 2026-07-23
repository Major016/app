package cn.caijiajia.htestauto.common.resp;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class MockGrayScaleConfig {

    private List<String> appWhiteList;

    private List<StandardMockGrayScaleConfig> mockInterfaceBlackList;

    private Map<String, List<String>> mockWhiteListV2;


    private List<String> mockAppBlackListV2;
}
