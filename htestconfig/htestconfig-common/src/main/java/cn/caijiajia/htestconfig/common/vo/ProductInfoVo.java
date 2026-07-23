package cn.caijiajia.htestconfig.common.vo;


import lombok.Data;

@Data
public class ProductInfoVo {

    /** 产品key */
    private String productKey;

    /** 产品name */
    private String productName;

    /** 产品线key */
    private String productLineKey;

    /** 产品线name */
    private String productLineName;

    /** 产品状态 */
    private String productStatus;

}
