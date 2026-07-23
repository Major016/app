package cn.caijiajia.htestconfig.dto.kb.resp;


import cn.caijiajia.htestconfig.domain.KnowledgeBaseProduct;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class KnowledgeBaseProductTreeResp extends KnowledgeBaseProduct {

    List<KnowledgeBaseModuleTreeResp> children;

}
