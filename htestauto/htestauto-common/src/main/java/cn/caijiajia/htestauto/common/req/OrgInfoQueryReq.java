package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.io.Serializable;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/4 19:55
 */
@Data
public class OrgInfoQueryReq implements Serializable {
    private static final long serialVersionUID = 1L;
    private String orgName;
}
