package cn.caijiajia.htestengine.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecuteDbVO {

    /** 数据库连接，例如：jdbc:mysql://localhost:3306 */
    private String url;

    /** 数据库名 */
    private String dbName;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 脚本内容 */
    private String script;

    /** 需要返回的参数名 */
    private List<String> fields;
}
