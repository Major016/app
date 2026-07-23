package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/9/4 14:56
 */
@Data
public class SendScriptParamDTO extends ExecuteMetaDTO {

    /**
     * 模板定义，组装框架后的代码数据
     */
    private String entityCodeDetail;


    /**
     * 远程地址
     */
    private String remoteHost;

    /**
     * 远程端口
     */
    private String remotePort;

}
