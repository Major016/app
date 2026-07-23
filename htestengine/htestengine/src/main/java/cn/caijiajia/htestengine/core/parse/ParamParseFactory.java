package cn.caijiajia.htestengine.core.parse;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author chenxiao
 * @date 2024/1/30
 */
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
