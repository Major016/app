package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/6/25 17:09
 **/

@Data
public class MockChangeLog {

    @Id
    private Long id;

    private Long sceneId;

    /** 变更类型：rule、resp */
    private String changeType;

    private String beforeValue;

    private String afterValue;

    private String createdBy;

    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;


}
