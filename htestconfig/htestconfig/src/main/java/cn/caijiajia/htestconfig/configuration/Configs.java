package cn.caijiajia.htestconfig.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.htestconfig.common.vo.CommonOptionVo;
import lombok.Getter;

import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class Configs {

    @ConfElement(name = "test_int")
    private Integer testInt;

    @ConfElement(name = "htestconfig_test_assistant_common_config")
    private Map<String, List<CommonOptionVo>> commonConfig;

}
