package cn.caijiajia.htestauto.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserOrgVO {

    private String userId;
    private String employeeNo;
    private String userName;
    private String orgId;
    private String orgName;
    private String pinyin;
}
