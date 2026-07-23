package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/10/9 16:15
 **/
@Data
public class EditEntityStepFieldReq {

    //step的id，可以查询出旧的step记录，获取oldFieldIds
    private Long id;

    //新的CodeDetail
    private String codeDetail;

    //新的id--keyWorld 或者是 自定义的 或者是函数的
    private Long keywordId;

    //实现方式：0-引用关键字、1-调用函数，2-自定义脚本
    private Integer type;

}
