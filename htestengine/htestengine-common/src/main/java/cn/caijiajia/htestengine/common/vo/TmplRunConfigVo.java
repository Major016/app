package cn.caijiajia.htestengine.common.vo;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/29 13:54
 */

@Data
public class TmplRunConfigVo {

    /**
     * 关键字-框架-名称
     */
    private String name;

    /**
     * 关键字-框架-类型
     */
    private Integer type=1;

    /**
     * 关键字-框架-执行引擎
     */
    private String engine;

    private List<TmplRunConfigVo> children;

}
