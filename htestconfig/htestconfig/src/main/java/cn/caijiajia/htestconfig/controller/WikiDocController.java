package cn.caijiajia.htestconfig.controller;


import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.common.resp.WikiPageChildrenResp;
import cn.caijiajia.htestconfig.common.resp.WikiPageTreeResp;
import cn.caijiajia.htestconfig.service.WikiDocService;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/doc")
public class WikiDocController {

    @Resource
    private WikiDocService wikiDocService;

    /**
     * 加载wiki树
     *
     * @param pageId          页面id
     * @return wiki树
     */
    @GetMapping("/getWikiTree/{pageId}")
    public CommonResp<WikiPageChildrenResp> loadWikiPageTree(@PathVariable(value = "pageId") String pageId) {
        return CommonRespUtil.getSuccess(wikiDocService.loadWikiPageTree(pageId));
    }

}
