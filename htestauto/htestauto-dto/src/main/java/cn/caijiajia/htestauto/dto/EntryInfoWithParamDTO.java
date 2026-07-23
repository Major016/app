package cn.caijiajia.htestauto.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/16
 */
@Data
public class EntryInfoWithParamDTO {

    private Long id;

    private String name;

    private Integer type;

    private String app;

    private String protocol;

    private String assembleAdapter;

    private String protocolAdapter;

    private String parseAdapter;

    private String scriptAdapter;

    private String description;

    private Integer status;

    private String createdBy;

    private String updatedBy;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 请求入口中的参数列表 */
    private List<EntryParamVO> params = Collections.emptyList();
}
