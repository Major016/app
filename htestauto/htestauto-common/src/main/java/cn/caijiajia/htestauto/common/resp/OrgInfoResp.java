package cn.caijiajia.htestauto.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/4 19:56
 */


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrgInfoResp {
    private String orgId;
    private String orgName;
}
