package cn.caijiajia.htestengine.core.handle;

import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author chenxiao
 * @date 2024/3/14
 */
@Component
public class HandleFactory {

    private static final Map<Integer, AbstractHandle> map = new ConcurrentHashMap<>();

    public AbstractHandle getByType(RunStepEnum stepEnum) {
        return map.get(stepEnum.getCode());
    }

    public void register(RunStepEnum stepEnum, AbstractHandle handle) {
        map.put(stepEnum.getCode(), handle);
    }

    public List<AbstractHandle> getAllHandle() {
        List<AbstractHandle> result = new ArrayList<>();
        map.forEach((key, value) -> result.add(value));
        return result;
    }
}
