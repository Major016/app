package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class TestAgent {

    @Id
    private Long id;


    private String ipAddress;


    private String ipPort;


    private String loginName;


    private String password;

    /** 0:下线，1：启用，2：忙碌 */
    private Integer status;

    /**
     * 0-调试用的机器，1-非调试用机器
     */
    private Integer group;

    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;

}