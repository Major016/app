package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 18:44
 **/
@Data
public class EditTestSectionReq {
    private Long id;
    private String name;
    private Integer status;
    private String description;
}
