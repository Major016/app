package cn.caijiajia.htestauto.appdto;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
@Data
public class SyncCaseInfoDTO {

    private String name;

    private String scopeId;

    private Integer nature;

    private Integer purpose;

    private String priority;

    private String remark;

    private String maintainer;

    private String type;

    private Integer status;
}
