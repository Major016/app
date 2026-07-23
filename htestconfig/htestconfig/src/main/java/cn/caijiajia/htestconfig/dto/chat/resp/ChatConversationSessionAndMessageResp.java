package cn.caijiajia.htestconfig.dto.chat.resp;


import cn.caijiajia.htestconfig.common.vo.CommonOptionVo;
import cn.caijiajia.htestconfig.domain.ChatConversationSession;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ChatConversationSessionAndMessageResp extends ChatConversationSession {

    private List<ChatConversationMessageResp> messages;

    private List<CommonOptionVo> modelOptions;

    private List<CommonOptionVo> chatTypeOptions;

    private String userName;

    private String userId;

    private String env;

}
