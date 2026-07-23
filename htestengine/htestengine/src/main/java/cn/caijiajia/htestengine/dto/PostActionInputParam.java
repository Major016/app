package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import lombok.Data;

/**
 * @author chenxiao
 * @date 2024/4/1
 */
@Data
public class PostActionInputParam extends ExecuteMetaDTO {

    /** 检查点的最终结果 */
    private Boolean assertResult;
}
