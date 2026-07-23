package cn.caijiajia.htestauto.appdto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/4/3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColumnInfoDTO {

    private static final long serialVersionUID = 1L;

    /** 解析出的列名
     * 例如：select ID as 编号，则columnName=编号
     * select ID ,则columnName=ID
     * */
    private String columnName;

    /** 原始列名
     * 例如：select ID as 编号，则columnExpr=ID
     * select t1.ID ,则columnExpr=t1.ID
     * */
    private String columnExpr;

    private String columnType;

    private String columnDesc;
}
