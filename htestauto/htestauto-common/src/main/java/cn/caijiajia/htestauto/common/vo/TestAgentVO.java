package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/1/13 11:01
 **/
@Data
public class TestAgentVO {

    private Long id;

    private String ipAddress;

    private String ipPort;

    private String loginName;

    private String password;

    private Integer status;

    /**
     * 0-调试用的机器，1-非调试用机器
     */
    private Integer group;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
