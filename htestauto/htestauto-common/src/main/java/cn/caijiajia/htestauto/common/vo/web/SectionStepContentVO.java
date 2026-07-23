package cn.caijiajia.htestauto.common.vo.web;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 11:40
 **/
@Data
public class SectionStepContentVO{

    /** TestSectionStep  */

    private Long id;


    private Long sectionId;

    private String name;


    private Integer status;


    private String key;

    private Integer type;


    private String keyword;


    private Long keywordId;


    private Integer sort;


    private String description;


    private String createdBy;


    private String updatedBy;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;


    private String codeDetail;

    /** TestSectionStep  */

    // 参数列表
    private List<StepFieldVO> stepFieldVOList;

    //关键字/函数-功能名
    private String commonName;

    //添加一个用例维度的的启用状态
    private String caseStatus="OFF";

    private Integer runStatus;

    /**
     * 步骤结果描述
     */
    private String result;

    /**
     * 传值断言类型
     */
    private Integer assertType;

}
