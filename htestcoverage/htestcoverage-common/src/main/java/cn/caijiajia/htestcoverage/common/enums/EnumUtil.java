package cn.caijiajia.htestcoverage.common.enums;

import java.util.Objects;
import java.util.function.Function;

/**
 * 枚举对象的处理工具
 *
 * @author yaojunguang
 */

public class EnumUtil {

    public static <E extends Enum<E>> E of(Integer value, Class<E> clazz, Function<E, Integer> valueExtractor) {
        if (value == null) {
            return null;
        }
        for (E item : clazz.getEnumConstants()) {
            if (Objects.equals(value, valueExtractor.apply(item))) {
                return item;
            }
        }
        return null;
    }

    public static <E extends Enum<E>> E of(Byte value, Class<E> clazz, Function<E, Byte> valueExtractor) {
        if (value == null) {
            return null;
        }
        for (E item : clazz.getEnumConstants()) {
            if (Objects.equals(value, valueExtractor.apply(item))) {
                return item;
            }
        }
        return null;
    }
}
