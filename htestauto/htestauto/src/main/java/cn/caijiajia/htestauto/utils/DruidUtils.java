package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.common.vo.TestMysqlConnectResult;
import cn.caijiajia.htestauto.exception.HTestAutoException;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * @author chenxiao
 * @date 2024/4/26
 */
public class DruidUtils {

    private static final String URL_FORMAT = "jdbc:mysql://%s:3306/%s?autoReconnect=false&useUnicode=true&characterEncoding=UTF-8&characterSetResults=UTF-8&useSSL=false";

    /** 测试mysql连接 */
    public static TestMysqlConnectResult testMysqlConnect(String databaseName, String url, String username, String password) {
        TestMysqlConnectResult result = new TestMysqlConnectResult();
        String finalUrl = String.format(URL_FORMAT, url, databaseName);
        try {
            Class.forName("com.mysql.jdbc.Driver");
            Connection connection = DriverManager.getConnection(finalUrl, username, password);
            connection.close();
            result.setSuccess(Boolean.TRUE);
            result.setMessage("测试连接成功");
            return result;
        } catch (Exception e) {
            result.setSuccess(Boolean.FALSE);
            result.setMessage("测试连接失败:" + e.getMessage());
            return result;
        }
    }

    public static void main(String[] args) {
        String name = "htestauto";
        String url = "cjjcommon.db.ali-bj-sit01.shuheo.net";
        String username = "shuhe_testin_dept";
        String password = "sit_user_d1146cc_73dfbc";
        testMysqlConnect(name, url, username, password);
    }

}
