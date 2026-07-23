package cn.caijiajia.htestauto.common.resp;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@Data
public class HTestOneResp {

    private String message;

    private Boolean success;

    private Object data;
}
