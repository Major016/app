package cn.caijiajia.htestauto.service.parse;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/23 16:09
 **/
@Component
public class ParamParseFactory {
    private static final Map<Integer, AbstractParamParse> map = new ConcurrentHashMap<>();

    public AbstractParamParse getByType(Integer type) {
        return map.get(type);
    }

    public void register(Integer type, AbstractParamParse paramParse) {
        map.put(type, paramParse);
    }
}
