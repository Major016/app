package cn.caijiajia.htestengine.domain;

import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Data
public class CaseDataDO extends BaseDO<Long> {

    private Long caseId;

    private String paramKey;

    private String paramValue;

    private Integer valueType;

    /** 复合型参数的json格式
     * @see
     * */
    private String valueDetail;

    private String env;

    /** 参数来源，1-接口本身；2-请求入口
     * @see cn.caijiajia.htestauto.dto.enums.CaseDataSourceEnum
     * */
    private Integer source;

    /** 参数所处的位置。用于标记请求入口中的参数化数据
     * @see cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum
     * */
    private String paramIn;

    /** 父节点key */
    private String parentKey;

    /** 时间戳 */
    private Long paramSeq;

    private String createdBy;

    private String updatedBy;
}
