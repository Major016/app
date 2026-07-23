package cn.caijiajia.htestauto.common.vo.web;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 15:03
 **/
@Data
public class TestSectionContentVO {

    /** 片段id */
    private Long id;

    /** 模板ID*/
    private Long entityId;

    /** 模板片段排序*/
    private Integer sort;

    /** 片段状态 ：0-禁用、1-启用*/
    private Integer status;

    /** 片段名称*/
    private String name;

    /** 片段KEY（系统生成SEC_xxxxx）*/
    private String key;

    /** 片段描述*/
    private String description;

    /** 创建人中文名 */
    private String createdBy;

    /** 更新人中文名 */
    private String updatedBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** 是否为root节点 */
    private Boolean isRoot = true;

    /** 步骤信息 */
    private List<SectionStepContentVO> children;

    //添加一个用例维度的的启用状态
    private String caseStatus="OFF";
}
