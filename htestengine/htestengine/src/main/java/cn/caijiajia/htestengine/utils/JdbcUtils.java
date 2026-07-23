package cn.caijiajia.htestengine.utils;

import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Arrays;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/29
 */
public class JdbcUtils {

    private static final Logger log = LoggerFactory.getLogger(JdbcUtils.class);

    private static final String URL_FORMAT = "jdbc:mysql://%s/%s?autoReconnect=false&useUnicode=true&characterEncoding=UTF-8&characterSetResults=UTF-8&useSSL=false";

    private static final String SQL_SPLIT_PATTERN = "(?<!\\\\);((?=(([^\\\"]*\\\"[^\\\"]*\\\")*[^\\\"]*$))(?=(([^\\']*\\'[^\\']*\\')*[^\\']*$)))"; // 正则表达式：分号分割，但忽略单引号和双引号中的分号

    public static String[] splitSqlScript(String sqlScript) {
        // 使用正则表达式分割SQL脚本字符串，并通过流进行过滤和转换
        // 使用splitterRegex分割SQL脚本，并排除空字符串
        return Arrays.stream(sqlScript.split(SQL_SPLIT_PATTERN))
                .map(String::trim) // 删除每个SQL语句前后的空白字符
                .filter(sql -> !sql.trim().isEmpty()) // 过滤掉空白行或者仅包含空白字符的行
                .toArray(String[]::new); // 将流中的元素转换为数组形式返回
    }

    /** 执行SQL语句，返回结果格式<columnName, columnValue>
     * 返回结果示例：
     * [
     *     {
     *         "任务编号": 62283,
     *         "任务负责人": "zhangsan123"
     *     },
     *     {
     *          "任务编号": 62284,
     *          "任务负责人": "zhangsan123"
     *     },
     * ]
     * */
    public static JSONArray executeSQL(String url, String dbName, String username, String password, String sql,
                                       List<String> fields) throws Exception {
        if (url.contains("prod") || url.contains("prd") || url.contains("pre")) {
            throw new HTestEngineException("禁止连接pre或者prod环境数据库");
        }
        String finalUrl = String.format(URL_FORMAT, url, dbName);
        Class.forName("com.mysql.jdbc.Driver");
        Connection connection = DriverManager.getConnection(finalUrl, username, password);

        Statement statement=null;
        try{
           statement = connection.createStatement();
        }catch (Exception e){
            log.error("数据库连接失败,database={},sql: {}", dbName, sql);
            throw new CjjClientException(500, "数据库连接失败,database=" +dbName+ e.getMessage());
        }

//        Statement statement = connection.createStatement();
        log.info("准备执行语句,database={},sql: {}", dbName, sql);
        JSONArray result = new JSONArray();

        try{
            if (SqlParseUtils.isSelectSql(sql)) {
                //为select语句，获取查询的列
                log.info("执行SELECT语句,database={},sql: {}", dbName, sql);
                ResultSet resultSet = statement.executeQuery(sql);
                while (resultSet.next()) {
                    JSONObject jsonObject = new JSONObject();
                    for (String field : fields) {
                        jsonObject.put(field, resultSet.getObject(field));
                    }
                    result.add(jsonObject);
                }
            } else {
                //非select语句，直接执行，无需获取执行结果
                String[] sqlCommands = splitSqlScript(sql);
                if (sqlCommands.length == 0) {
                    return result;
                } else if (sqlCommands.length == 1){
                    log.info("执行非SELECT单语句,database={},sql: {}", dbName, sql);
                    statement.execute(sql);
                } else {
                    for (String singleSql : sqlCommands) {
                        log.info("执行非SELECT多语句,database={},sql: {}", dbName, singleSql);
                        statement.addBatch(singleSql);
                    }
                    statement.executeBatch();
                }
            }

        }catch (Exception e){

            statement.close();
            connection.close();
            log.error("执行SQL语句失败,database={},sql: {}", dbName, sql);
            throw new CjjClientException(500, "执行SQL语句失败,sql=" +sql+ e.getMessage());
        }

        statement.close();
        connection.close();
        return result;
    }

    public static void main(String[] args) {
        String url = "devloan.db.ali-bj-dev01.shuheo.net";
        String user = "dev_user_597399d";
        String password = "dev_user_597399d_4cda00";
        String sql0 = "select `id` as `任务ID`, `actor` as `任务负责人`, `number` as `任务编号` from test_task order by number desc limit 0, 5;";
        String sql1 = "update test_task set name='测试执行任务1' where number=1";
        String sql2 = "update test_task set name='测试执行任务1' where number=1;update test_task set name='测试执行任务2' where number=2;update test_task set name='测试执行任务3' where number=3";
        String sql = "update test_task set name='测试执行任务1' where number=1;\n" +
                "  update test_task set name='测试执行任务2' where number=2;\n" +
                "update test_task set name='测试执行任务3' where number=3;  ";
        ImmutableList<String> fields = ImmutableList.of("任务负责人", "任务编号");
        try {
            JSONArray res = executeSQL(url, "metersphere", user, password, sql, fields);
            res.forEach(item -> System.out.println(JSON.toJSONString(item)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
