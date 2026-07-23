package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
@Data
public class TestMysqlConnectResult {

    /** 测试连接是否成功 */
    private Boolean success;

    /** 测试连接失败，错误信息 */
    private String message;
}
