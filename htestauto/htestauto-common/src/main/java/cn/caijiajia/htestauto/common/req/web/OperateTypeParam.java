package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 10:49
 **/
@Data
public class OperateTypeParam {

    /** 模板片段类型：1-空白片段、2-复制其他片段*/
    private Integer type=1;

    /** 复制其他片段的ID*/
    private Long copySectionId;

    /** 片段位置：1-添加、2-插入片段*/
    private Integer position=1;

    /** 插入片段时，插入位置片段ID*/
    private Long posSectionId;

}
