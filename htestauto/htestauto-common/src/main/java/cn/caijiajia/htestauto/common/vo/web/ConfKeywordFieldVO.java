package cn.caijiajia.htestauto.common.vo.web;


import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/24 13:40
 **/
@Data
public class ConfKeywordFieldVO {

    /** ConfKeyword  */

    private Long id;

    private String name;

    private String functionName;

    private Integer type;

    private Integer status;

    private String engine;


    private String key;


    private String description;

    private String createdBy;


    private String updatedBy;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;

    private String codeDetail;

    private String scriptType;

    /** 负责组 */
    private String org;

    /** 负责人 */
    private String owner;

    /** 是否可编辑 */
    private Integer editable=0;

    /** ConfKeyword */

    List<ConfFieldVO> confFieldList;
}
