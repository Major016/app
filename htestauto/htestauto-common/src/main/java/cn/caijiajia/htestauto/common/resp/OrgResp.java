package cn.caijiajia.htestauto.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/4 20:03
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrgResp {

    private String orgId;
    private String orgName;
    private String parentId;
    private Integer order;
    private String pathId;
    private String pathLabel;
    private String orgType;
    /**
     * NORMAL/
     */
    private String status;
}