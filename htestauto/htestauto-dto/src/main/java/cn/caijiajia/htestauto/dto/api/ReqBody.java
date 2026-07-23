package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReqBody {

    /**
     * 媒体类型：application/json
     */
    private String mediaType;
    /**
     * 请求体描述
     */
    private String description;
    /**
     * 请求体参数结构
     */
    private SchemaInfo schema = new SchemaInfo();
    /**
     * 请求体示例
     */
    private String example;
}
