package cn.caijiajia.htestauto.common.req;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/3/13
 */
@Data
public class ReplaceCaseEnvReq extends CaseEnvReq {

    private String newEnv;
}
