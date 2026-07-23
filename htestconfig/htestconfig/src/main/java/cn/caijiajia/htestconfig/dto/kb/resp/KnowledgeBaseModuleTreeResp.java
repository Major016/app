package cn.caijiajia.htestconfig.dto.kb.resp;


import cn.caijiajia.htestconfig.domain.KnowledgeBaseModule;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class KnowledgeBaseModuleTreeResp extends KnowledgeBaseModule {

    List<KnowledgeBaseFunctionTreeResp> children;

}
