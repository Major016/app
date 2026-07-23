package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/26 16:23
 **/

@Data
public class MockConfFunction {

    @Id
    private Long id;

    /** 函数名,唯一 */
    private String functionName;

    /** 函数功能说明 */
    private String name;

    /** 参数个数 */
    private Integer paramNum;

    /** 参数列表 */
    private String paramList;

    /** 函数带参数 */
    private String title;

    private String description;

    /** 详细代码 */
    private String codeDetail;


    private String createdBy;

    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

}
