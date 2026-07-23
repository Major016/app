package cn.caijiajia.htestauto.common.resp;


import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class MathBodyRuleResp {

    Map<String, Object> resultMap = new HashMap<>();

    String respBody;
}
