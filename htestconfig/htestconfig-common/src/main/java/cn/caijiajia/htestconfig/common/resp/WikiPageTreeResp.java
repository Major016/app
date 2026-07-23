package cn.caijiajia.htestconfig.common.resp;

import lombok.Data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * wiki页面树resp
 *
 * @author wanpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WikiPageTreeResp {
    /**
     * wiki page_id
     */
    private String id;
    /**
     * wiki title
     */
    private String title;
    /**
     * 是否已存在
     */
    private boolean exist;
    /**
     * 页面url
     */
    private String url;
    /**
     * 子页面
     */
    private List<WikiPageTreeResp> children;
}
