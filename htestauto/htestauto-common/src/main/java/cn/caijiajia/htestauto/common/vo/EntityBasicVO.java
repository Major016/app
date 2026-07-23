package cn.caijiajia.htestauto.common.vo;

import cn.caijiajia.htestauto.dto.api.ApiStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntityBasicVO {

    /** apiId或者数据源主键ID */
    private String entityId;

    /** 测试对象名称，格式：
     * api: {apiUrl} {apiName}
     * db:  {数据源名称}
     * */
    private String entityName;

    /** 应用 */
    private String entityApp;

    /** 类型 */
    private Integer entityType;

    /** 接口版本 */
    private String entityVersion;

    /** 接口状态 */
    private String apiStatus;

    /** 接口路径 */
    private String apiPath;

    /** 接口方法: GET/POST */
    private String apiMethod;
}
