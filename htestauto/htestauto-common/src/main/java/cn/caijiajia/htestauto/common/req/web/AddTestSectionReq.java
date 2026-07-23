package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/20 17:03
 **/
@Data
public class AddTestSectionReq extends OperateTypeParam {

    /** 模板片段ID*/
    //private Long id;

    /** 模板ID*/
    private Long entityId;

    /** 模板片段排序*/
    private Integer sort;

    /** 片段状态 ：0-禁用、1-启用*/
    private Integer status=1;

    /** 片段名称*/
    private String name;

    /** 片段KEY（系统生成SEC_xxxxx）*/
    private String key;

    /** 片段描述*/
    private String description;



}
