package cn.caijiajia.htestauto.common.vo.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/19 10:17
 **/
@Data
public class OutputDetailVO {

    /** 输出信息/文件名 */
    private String name;

    /** 输出类型 */
    private Integer type;

    /** 文件地址 */
    private String fieldUrl;

}
