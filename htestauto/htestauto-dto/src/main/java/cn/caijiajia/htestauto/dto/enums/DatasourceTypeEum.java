package cn.caijiajia.htestauto.dto.enums;

/**
 * @author chenxiao
 * @date 2024/2/29
 * 数据源类型
 */
public enum DatasourceTypeEum {

    MYSQL(1, "mysql"),
    REDIS(2, "redis"),
    DATAPHIN(3, "dataphin"),
    POLARDB(4, "polardb"),
    TIDB(5, "tidb"),
    MONGODB(6, "mongodb"),
    ;

    DatasourceTypeEum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    private Integer code;
    private String name;

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
