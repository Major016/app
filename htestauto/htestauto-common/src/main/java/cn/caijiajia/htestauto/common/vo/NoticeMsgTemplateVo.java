package cn.caijiajia.htestauto.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/26 18:23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeMsgTemplateVo {

    /**
     * 匹配表达式
     */
    private String expression;

    /**
     * 模板
     */
    private String template;

}

