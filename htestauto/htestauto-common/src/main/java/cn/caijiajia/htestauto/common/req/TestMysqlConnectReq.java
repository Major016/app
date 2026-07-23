package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
@Data
public class TestMysqlConnectReq {

    private String url;

    private String username;

    private String password;

    /** 数据库名称 */
    private String database;
}
