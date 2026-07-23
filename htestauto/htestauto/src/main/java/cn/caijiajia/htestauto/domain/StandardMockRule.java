package cn.caijiajia.htestauto.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

@Data
public class StandardMockRule {
    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 前端页面ID
     */
    private String uuid;
    /**
     * 规则ID
     */
    private Long sceneId;
    /**
     * 类型：req_header, req_cookie, req_query, req_path, req_body, rsp_header, rsp_cookie, rsp_body
     */
    private String type;
    /**
     * 规则入参
     */
    private String param;
    /**
     * 操作符
     */
    private String operation;
    /**
     * 预期值
     */
    private String value;
    /**
     * 函数
     */
    private String function;
    /**
     * 函数值，多值以逗号分隔
     */
    private String functionParam;
    /**
     * 链接符
     */
    private String conjunction;
    /**
     * 父ID
     */
    private String parentId;
    /**
     * 排序
     */
    private Integer sort;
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