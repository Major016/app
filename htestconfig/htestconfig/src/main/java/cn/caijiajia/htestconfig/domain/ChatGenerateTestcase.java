package cn.caijiajia.htestconfig.domain;

import lombok.Data;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * 自动生成测试用例表
 */
@Data
public class ChatGenerateTestcase {

    @Id
    private Long id;

    /** 消息ID */
    private Long messageId;

    /** 用例名称 */
    private String name;

    /** 用例类型 */
    private String type;

    /** 用例优先级 */
    private String priority;

    /** 用例状态 */
    private String status;

    /** 用例性质 */
    private Integer nature;

    /** 用例用途 */
    private Integer purpose;

    /** 用例负责人 */
    private String maintainer;

    /** 需求ID */
    private String demandId;

    /** 需求名称 */
    private String demandName;

    /** 前置条件 */
    private String prerequisite;

    /** 测试步骤（JSON格式） */
    private String steps;

    /** 备注 */
    private String remark;

    /** 标签 */
    private String tags;

    /** 用例排序 */
    private Integer sort;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}


