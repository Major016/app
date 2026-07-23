package cn.caijiajia.htestconfig.common.resp;

import lombok.Data;
import java.util.List;

/**
 * Wiki页面子节点响应
 * 
 * @author chenjincheng
 * @date 2028/08/27
 */
@Data
public class WikiPageChildrenResp {

    /** 页面ID */
    private String id;

    /** 页面标题 */
    private String title;

    /** 是否存在 */
    private Boolean exist;

    /** 页面URL */
    private String url;

    /** 子页面列表 */
    private List<WikiPageChildrenResp> children;

}

