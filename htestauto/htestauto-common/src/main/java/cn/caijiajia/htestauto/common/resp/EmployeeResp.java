package cn.caijiajia.htestauto.common.resp;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@Data
public class EmployeeResp {

    private String userId;
    private String username;
    private String name;
    private String commonName;
    private String employeeNo;
    private String mobile;
    private String email;
    private String orgId;
    private String orgPathId;
    private String orgPathLabel;
}
