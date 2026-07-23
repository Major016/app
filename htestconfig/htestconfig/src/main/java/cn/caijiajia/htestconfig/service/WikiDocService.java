package cn.caijiajia.htestconfig.service;

import cn.caijiajia.htestconfig.common.resp.WikiPageChildrenResp;
import cn.caijiajia.htestconfig.comp.HTestAiComp;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class WikiDocService {

    @Resource
    private HTestAiComp hTestAiComp;

    public WikiPageChildrenResp loadWikiPageTree(String pageId) {

        List<String> pageIds = hTestAiComp.checkPageExist(pageId);
        if (CollectionUtils.isEmpty(pageIds)) {
            return new WikiPageChildrenResp();
        }
        return hTestAiComp.getPageChildren(pageId);
    }
}
