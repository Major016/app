package cn.caijiajia.htestauto.dto.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {

    /**
     * 响应id ,唯一标识
     */
    private String respId;
    /**
     * http状态码
     */
    private Integer code;
    /**
     * 响应结果名称
     */
    private String message;
    /**
     * 媒体类型
     */
    private String mediaType;
    /**
     * 参数结构
     */
    private SchemaInfo schema;
    /**
     * 返回成功示例
     */
    private String successExample;
    /**
     * 返回失败示例
     */
    private String failedExample;

    /**
     * 响应头参数
     */
    private List<HeaderParameter> headers = new ArrayList<>();
}
