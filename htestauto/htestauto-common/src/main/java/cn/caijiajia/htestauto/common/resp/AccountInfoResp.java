package cn.caijiajia.htestauto.common.resp;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author chenjincheng
 * @date 2025/3/24
 */
@Data
public class AccountInfoResp {

    /**
     * 主键
     */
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
     * MAC地址列表
     */
    private List<AccountMac> macList;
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