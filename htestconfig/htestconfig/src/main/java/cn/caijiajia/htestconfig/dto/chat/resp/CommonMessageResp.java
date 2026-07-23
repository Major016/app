package cn.caijiajia.htestconfig.dto.chat.resp;


import lombok.Data;

@Data
public class CommonMessageResp {

    /** 角色 */
    private String role;

    /** 消息内容 */
    private String content;


    /** 消息Key */
    private String messageKey;

}
