package cn.caijiajia.htestengine.common.vo;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/3/12 11:26
 **/
@Data
public class FuncParseResult {

    /**
     * 函数列表
     */
    //private List<FunctionArrayDataVO> funcList;

    /**
     * 注释
     */
    private List<String> commentList;

    /**
     * 引入的包和模块
     */
    private List<String> moduleList;

    private String codeDetail;

}
