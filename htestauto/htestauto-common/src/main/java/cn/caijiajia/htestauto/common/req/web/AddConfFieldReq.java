package cn.caijiajia.htestauto.common.req.web;

import cn.caijiajia.htestauto.common.vo.EntryParamValue;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 11:21
 **/
@Data
public class AddConfFieldReq {

    /** 参数来源，1:步骤|2:函数|3:请求入口 */
    private String source;

    private String name;

    /** 来源ID， function_name,函数func|步骤key */
    private String source_id;

    /** 是否参数化：0-否、1-是 */
    private Integer type=0;

    /** 各个环境设置的参数值 */
    //private List<EntryParamValue> envValues = Collections.emptyList();
    private String values;
}
