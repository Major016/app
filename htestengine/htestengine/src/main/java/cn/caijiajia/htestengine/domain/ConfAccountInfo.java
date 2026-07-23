package cn.caijiajia.htestengine.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;


/**
 * @author chenjincheng
 * @date 2025/3/24
 */
@Data
public class ConfAccountInfo {
    /**
     * 自增主键
     */
    @Id
    private Long id;
    /**
     * 账号
     */
    private String account;
    /**
     * 密码
     */
    private String password;
    /**
     * 密钥
     */
    private String key;
    /**
     * MAC地址
     */
    private String mac;
    /**
     * 负责人姓名
     */
    private String owner;
    /**
     * 负责组名，如：风险中台测试组
     */
    private String org;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 更新人
     */
    private String updatedBy;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}