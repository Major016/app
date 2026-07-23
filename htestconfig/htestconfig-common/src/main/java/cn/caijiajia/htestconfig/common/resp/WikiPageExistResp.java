package cn.caijiajia.htestconfig.common.resp;

import lombok.Data;
import java.util.List;

/**
 * Wiki页面存在性检查响应
 * 
 * @author chenjincheng
 * @date 2028/08/27
 */
@Data
public class WikiPageExistResp {

    /** 存在的页面ID列表 */
    private List<String> page_list;

}

