package cn.caijiajia.htestengine.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/12
 */
@Data
public class DebugScriptReq {

    /** python脚本内容 */
    private String codeDetail;

    /** 函数名 */
    private String functionName;

    /** 脚本需要的参数
     * 由于python为动态类型，所以无需指定参数名称和类型，只需要按照顺序传入即可
     * */
    private List<String> params;
}
