package cn.caijiajia.htestconfig.common.req;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 通用配置查询请求
 */
@Data
public class CommonConfigQueryReq {

    /**
     * 配置键，唯一标识
     */
    private String configKey;

    /**
     * 配置键列表（IN查询）
     */
    private List<String> configKeyList;

    /**
     * 配置值（模糊查询）
     */
    private String configValue;

    /**
     * 配置描述（模糊查询）
     */
    private String description;

    /**
     * 是否启用：0-禁用|1-启用
     */
    private List<Integer> isEnabledList;

    /**
     * 是否删除：0-未删除|1-已删除
     */
    private Integer isDel;

    /**
     * 创建人中文名
     */
    private String createdBy;

    /**
     * 更新人中文名
     */
    private String updatedBy;

    /**
     * 创建时间开始
     */
    private LocalDateTime createdAtStart;

    /**
     * 创建时间结束
     */
    private LocalDateTime createdAtEnd;

    /**
     * 更新时间开始
     */
    private LocalDateTime updatedAtStart;

    /**
     * 更新时间结束
     */
    private LocalDateTime updatedAtEnd;
}

