package cn.caijiajia.htestauto.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class SetItemsValueReq implements Serializable {
    private static final long serialVersionUID = -3765601725842589584L;

    /**
     * 用例id
     */
    private Long caseId;

    private Long SceneId;
    /**
     * 参数key（唯一标识）
     */
    private String paramKey;
    /**
     * 参数值
     */
    private String paramValue;
    /**
     * 参数值类型：1-常值, 2-复合型, 3-数据类用例的数据格式
     */
    private Integer valueType;
    /**
     * 类型为复合型时具体的json格式，数据类用例的参数脚本
     */
    private String valueDetail;
    /**
     * 环境
     */
    private String env;
    /**
     * 参数来源，1-接口本身；2-请求入口
     */
    private Integer source;
    /**
     * 参数所属位置，标记请求入口中的参数化数据
     */
    private String paramIn;
    /**
     * 父节点key
     */
    private String parentKey;
    /**
     * 添加item时的时间戳
     */
    private Long paramSeq;
}
