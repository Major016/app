package cn.caijiajia.htestengine.common.resp;


import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ApplicationWhiteListResp {

    private Map<String, List<String>> appNameAndPathList;
}
