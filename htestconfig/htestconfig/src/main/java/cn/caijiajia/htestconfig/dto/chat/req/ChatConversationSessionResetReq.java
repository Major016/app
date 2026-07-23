package cn.caijiajia.htestconfig.dto.chat.req;


import lombok.Data;

@Data
public class ChatConversationSessionResetReq {

    private String userName;

    private String modelName;

    private String chatType;

}
