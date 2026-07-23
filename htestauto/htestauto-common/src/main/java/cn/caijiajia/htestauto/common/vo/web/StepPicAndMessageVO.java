package cn.caijiajia.htestauto.common.vo.web;

import lombok.Data;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/9/10 15:56
 */
@Data
public class StepPicAndMessageVO {

    /**
     * 图片地址
     */
    private String picUrl;


    /**
     * 步骤结果描述，错误信息
     */
    private String result;


    /**
     * 输出信息
     */
    private List<OutputDetailVO> output;



}
