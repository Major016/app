package cn.caijiajia.htestauto.domain;

import cn.caijiajia.htestauto.dto.enums.CaseDataSourceEnum;
import cn.caijiajia.htestauto.dto.enums.ValueTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Id;
import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/20 16:33
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StandardMockRespData {

    @Id
    private Long id;

    /** 用例ID */
    private Long sceneId;

    /** apicenter,参数key */
    private String paramKey;

    /** 参数value */
    private String paramValue;

    /** 类型
     * @see ValueTypeEnum
     * */
    private Integer valueType;

    /** 参数值详情，json数据格式如下
     * @see cn.caijiajia.htestauto.dto.ValueDetailDTO
     * */
    private String valueDetail;

    /** 环境 */
    private String env;

    /** 参数来源，1-接口本身；2-请求入口
     * @see CaseDataSourceEnum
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

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
