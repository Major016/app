package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

@Data
public class AccountMacReq {

    /**
     * mac名称
     */
    private String macName;

    /**
     * mac地址
     */
    private String macAddr;

    /**
     * 原mac名称
     */
    private String oldMacName;

}

