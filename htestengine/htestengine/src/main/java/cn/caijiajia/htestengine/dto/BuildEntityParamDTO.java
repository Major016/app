package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestengine.domain.TestEntity;
import cn.caijiajia.htestengine.dto.execute.ExecuteMetaDTO;
import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/28 10:18
 */
@Data
public class BuildEntityParamDTO extends ExecuteMetaDTO {

    /** 模板定义，带实际值 */
    private TestEntityContentVO entityContent;

    /** 模板定义 */
    private TestEntity testEntity;

    /**
     * 是否新建浏览器
     */
    //private Boolean newBrowser;

    /**
     * 浏览器模式：PRIVATE-独占, REUSE-复用
     */
    private String browserMode;
}
