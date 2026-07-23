package cn.caijiajia.htestauto.enums;

import lombok.Getter;

/**
 * @author chenjincheng
 * @date 2025/5/9
 * @desc Mock灰度配置等
 */
@Getter
public enum MockGrayScaleTypeEnum {

    MOCK_WHITE_LIST_APP("app", "Mock平台灰度应用配置"),
    MOCK_WHITE_LIST_INTERFACE("api", "Mock平台接口黑名单配置"),
    H_TEST_AUTO_GRAY_SCALE_APP("h_app", "HTestAuto获取生产配置应用"),
    ;

    private final String code;

    private final String description;

    MockGrayScaleTypeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }


}
