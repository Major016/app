package cn.caijiajia.htestconfig.dto.kb.resp;


import cn.caijiajia.htestconfig.domain.KnowledgeBaseFeature;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFunction;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class KnowledgeBaseFunctionTreeResp extends KnowledgeBaseFunction {

    List<KnowledgeBaseFeature> children;

}
