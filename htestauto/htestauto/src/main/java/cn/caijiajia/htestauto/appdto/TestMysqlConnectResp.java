package cn.caijiajia.htestauto.appdto;

import cn.caijiajia.htestauto.common.vo.TestMysqlConnectResult;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
@Data
public class TestMysqlConnectResp {

    private Integer code;

    private String message;

    private TestMysqlConnectResult data;
}
