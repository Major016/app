package cn.caijiajia.htestauto.common.req.func;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/10 19:25
 **/
@Data
public class DownLoadCodeReq {

    /** 函数id */
    private Long id;

    /** 函数名,唯一 */
    private String functionName;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 函数代码 */
    private String codeDetail;

}
