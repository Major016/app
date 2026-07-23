package cn.caijiajia.htestauto.dto.enums;

import lombok.Getter;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/15 16:53
 **/
@Getter
public enum OutputTypeEnum {

    PRINT(1,"输出"),
    FILE(2,"文件");

    private Integer code;
    private String desc;

    OutputTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }


    public static Set<String> getOutputNames() {

        return Stream.of(OutputTypeEnum.values())
                .map(OutputTypeEnum::name)
                .collect(Collectors.toSet());
    }


    public static Integer getCode(String name) {
        return Stream.of(OutputTypeEnum.values())
                .filter(outputType -> outputType.name().equals(name))
                .findFirst()
                .map(OutputTypeEnum::getCode)
                .orElse(null);
    }
}
