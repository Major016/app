package cn.caijiajia.htestauto.domain;


import lombok.Data;
import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * Title: MOCK场景策略-函数规则表
 * Description: MOCK场景策略-函数规则表
 * Copyright: 数禾科技 Copyright(c) 2025-04-16
 *
 * @author chenjincheng
 */
@Data
public class StandardMockRuleConfig {
    /**
     * 主键ID
     */
    @Id
    private Long id;
    /**
     * 名称
     */
    private String name;
    /**
     * 类型：req_header, req_path, req_query, req_body
     */
    private String type;

    /**
     * 列名
     */
    private String typeColumn;

    /**
     * 函数名
     */
    private String ruleFunction;
    /**
     * 函数入参Demo
     */
    private String inputParam;
    /**
     * 函数类型
     */
    private String functionType;
    /**
     * 是否删除：0-不删除，1-删除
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
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 函数入参类型
     */
    private String inputType;

    /**
     * 函数入参是否必填
     */
    private String isRequired;
}

