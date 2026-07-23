package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.appdto.ColumnInfoDTO;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.parser.SQLParserUtils;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 * @author chenxiao
 * @date 2024/4/2
 */
public class SqlParseUtils {


    public static final String COLUMN_NAME_KEY = "columnName";
    public static final String COLUMN_TYPE_KEY = "columnType";
    public static final String COLUMN_LOGIC_KEY = "columnLogic";

    public static final String BLANK = " ";
    public static final String SEMICOLON = ";";
    public static final String BLANK_REG = " {2,}";
    public static final int WORD_PER_LINE = 4;


    public static void grammarMysqlCheck(String sql) {
        try {
            SQLUtils.parseStatements(sql, DbType.mysql);
        } catch (ParserException e) {
            throw new HTestAutoException("SQL语法错误: " + e.getMessage());
        }
    }

    /**
     * 是否有多条sql
     * @param sql
     */
    public static void multiMySqlCheck(String sql) {
        List<SQLStatement> sqlStatements = SQLUtils.parseStatements(sql, DbType.mysql);
        int selectCount = 0;
        for (SQLStatement sqlStatement : sqlStatements) {
            if (sqlStatement instanceof SQLSelectStatement) {
                selectCount++;
            }
        }
        if (selectCount > 1) {
            throw new HTestAutoException("SQL中存在多条select语句,不能运行");
        }
    }

    /** 判断是否为查询语句 */
    public static boolean isSelectSql(String sql) {
        List<SQLStatement> sqlStatements = SQLUtils.parseStatements(sql, DbType.mysql);
        for (SQLStatement sqlStatement : sqlStatements) {
            if (sqlStatement instanceof SQLSelectStatement) {
                return true;
            }
        }
        return false;
    }

    /**
     * 解析执行入参, 例如：#{userId}
     * @param sql
     * @return
     */
    public static List<String> parseExecuteParamV2(String sql) {
        return PatternUtils.findParamsV2(sql);
    }

    /**
     * 解析关键字、函数参数里的$local_by$  例如：driver.find_element($local_by$，$local_value$)
     * @param code
     * @return
     */
    public static Set<String> parseField(String code) {
        return PatternUtils.findFieldParams(code);
    }
    

    /**
     * 解析sql的查询逻辑,适用挖掘和定义注册；sql中带别名
     * 非宽表注册逻辑解析
     *
     * @param sql
     * @return {"uid":"count as xxx","name":"name as name"}
     */
    public static Map<String, Map<String, String>> parseMunualSelectParamMap(String sql) {
        LinkedHashMap<String, Map<String, String>> paramSelectExprMap = Maps.newLinkedHashMap();
        List<SQLStatement> sqlStatements = SQLUtils.parseStatements(sql, DbType.mysql);
        SQLSelectQuery sqlSelectQuery = null;
        for (SQLStatement sqlStatement : sqlStatements) {
            if (sqlStatement instanceof SQLSelectStatement) {
                SQLSelectStatement statement = (SQLSelectStatement) sqlStatement;
                SQLSelect sqlSelect = statement.getSelect();
                sqlSelectQuery = sqlSelect.getQuery();
            }
            if (null != sqlSelectQuery) {
                break;
            }
        }
        if (null != sqlSelectQuery) {
            if (sqlSelectQuery instanceof SQLSelectQueryBlock) {
                SQLSelectQueryBlock sqlSelectQueryBlock = (SQLSelectQueryBlock) sqlSelectQuery;
                List<SQLSelectItem> sqlSelectItemList = sqlSelectQueryBlock.getSelectList();
                for (SQLSelectItem sqlSelectItem : sqlSelectItemList) {
                    String alias = sqlSelectItem.getAlias();
                    String expr = sqlSelectItem.getExpr().toString();
                    if (null == alias) {
                        if (PatternUtils.isCalculateParam(sqlSelectItem.getExpr().toString())) {
                            throw new HTestAutoException("字段解析异常：存在无别名字段"+sqlSelectItem.getExpr());
                        }
                        int idx = expr.indexOf(".");
                        alias = idx > 0 ? StringUtils.split(expr, ".")[1].replace("`", "") :
                                expr.replace("`", "");
                    }
                    Map<String, String> exprMap = Maps.newLinkedHashMap();
                    exprMap.put(COLUMN_TYPE_KEY, "");
                    exprMap.put(COLUMN_LOGIC_KEY, expr.replaceAll("`", ""));
                    if (!paramSelectExprMap.containsKey(alias)) {
                        paramSelectExprMap.put(alias, exprMap);
                    } else {
                        throw new HTestAutoException("字段解析异常：别名重复"+sqlSelectItem.getAlias() );
                    }
                }
            } else if (sqlSelectQuery instanceof SQLUnionQuery) {
                SQLUnionQuery sqlUnionQuery = (SQLUnionQuery) sqlSelectQuery;
                SQLSelectQuery leftSelect = sqlUnionQuery.getLeft();
                if (leftSelect instanceof SQLSelectQueryBlock) {
                    SQLSelectQueryBlock sqlSelectQueryBlock = (SQLSelectQueryBlock) leftSelect;
                    return parseMunualSelectParamMap(sqlSelectQueryBlock.toString());
                }
            }
        }
        return paramSelectExprMap;
    }

    /**
     * 计算任务sql解析校验
     * @param sql
     */
    public static void validateSql(String sql) {
        try {
            SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(sql, DbType.mysql);
            parser.parseStatementList();
        } catch (Exception e) {
            throw new HTestAutoException("数据内容格式非法");
        }
    }

    public static List<ColumnInfoDTO> parseColumnList(String logicContent) {
        List<ColumnInfoDTO> columnInfoDTOList = new ArrayList<>();
        //解析参数
        Map<String, Map<String, String>> selectParamMap = SqlParseUtils.parseMunualSelectParamMap(logicContent);
        for (Map.Entry<String, Map<String, String>> entry : selectParamMap.entrySet()) {
            ColumnInfoDTO columnInfoDto = new ColumnInfoDTO();
            String key = entry.getKey();
            //select id as '编号'，
            if (key.charAt(0) == '"' && key.charAt(key.length()-1) == '"') {
                key = key.substring(1, key.length()-1);
            }
            columnInfoDto.setColumnName(key);
            columnInfoDto.setColumnExpr(entry.getValue().get(SqlParseUtils.COLUMN_LOGIC_KEY));
            columnInfoDTOList.add(columnInfoDto);
        }
        return columnInfoDTOList;
    }

    public static void main(String[] args) {
        String sql0 = "-- 测试\n" +
                "-- 查询语句\n" +
                "select\n" +
                "  `id` as '编号',\n" +
                "  `name` as 名称,\n" +
                "  time\n" +
                "  \n" +
                "from\n" +
                "  metersphere.`test_flow`\n" +
                "where id = #{输入ID} and time between #{开始时间} and #{结束时间}\n";
        String sql = "select t1.id as 编号，t1.name as 名称, t2.time as '测试时间' from test_task t1 left join test_flow t2 on t1.id=t2.id and t1.id=#{目标ID} where t1.id != #{测试ID} and t2.name != #{测试输入名称}";
        String sql2 = "update test_task set name=#{输入name} where id = #{输入ID}";

        String sql3 = "insert into test_task (`id`,`name`) values (#{输入ID1}, #{输入name1});\n"
                + "insert into test_task (`id`,`name`) values (#{输入ID2}, #{输入name2});\n"
                + "insert into test_task (`id`,`name`) values (#{输入ID3}, #{输入name3});\n"
                ;

        String sql4 = "select t1.id, t1.name from test_task where id in (select id from test_flow where flow_id=#{输入flowId})";

        grammarMysqlCheck(sql0);
        multiMySqlCheck(sql0);
        validateSql(sql0);

        List<String> params = SqlParseUtils.parseExecuteParamV2(sql0);
        System.out.println("params=" + params);

        List<ColumnInfoDTO> result = parseColumnList(sql0);
        System.out.println("out:");
        result.forEach(System.out::println);

    }
}
