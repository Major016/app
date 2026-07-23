package cn.caijiajia.htestauto.common.vo.web;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/28 10:47
 **/
@Data
public class ConfFieldVO {
    private Long id;

    private Integer source;

    private Long sourceId;

    private String key;

    private String name;

    /** 是否参数化：0-否、1-是 */
    private Integer parameterized;

    /** 参数化-否:参数值|是:参数名 */
    //private String value;

    private String createdBy;

    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** 默认值 */
    private String value;

    /** 参数说明 */
    private String description;
}
