package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/13
 */
@Data
public class EntryParamValue {

    /** 环境 */
    private String env;

    /** 不同环境设置的值 */
    private String value;
}
