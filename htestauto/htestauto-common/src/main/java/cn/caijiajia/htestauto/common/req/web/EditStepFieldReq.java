package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/26 15:24
 **/
@Data
public class EditStepFieldReq {

    private String value;

    private Integer parameterized;

    private Long FieldId;
}
