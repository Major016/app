package cn.caijiajia.htestconfig.dto.chat.resp;

import cn.caijiajia.htestconfig.domain.ChatGenerateRule;
import lombok.Data;
import lombok.EqualsAndHashCode;


@EqualsAndHashCode(callSuper = true)
@Data
public class ChatGenerateRuleResp extends ChatGenerateRule {

    private String accept;

    private String acceptTime;

}
