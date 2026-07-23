package cn.caijiajia.htestauto.dto.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/31
 * 请求入口配置的参数类型
 */
public enum EntryParamTypeEnum {

    REQ_HEADER("req_header", "请求header"),
    REQ_COOKIE("req_cookie", "请求cookie"),
    REQ_QUERY("req_query", "请求query参数"),
    REQ_PATH("req_path", "请求path参数"),
    REQ_BODY("req_body", "请求body"),
    RSP_HEADER("rsp_header", "响应header"),
    RSP_COOKIE("rsp_cookie", "响应cookie"),
    RSP_BODY("rsp_body", "响应body"),
    ;

    EntryParamTypeEnum(String name, String description) {
        this.name = name;
        this.description = description;
    }

    private String name;

    private String description;

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public static List<String> reqTypes() {
        List<String> result = new ArrayList<>();
        result.add(EntryParamTypeEnum.REQ_HEADER.name);
        result.add(EntryParamTypeEnum.REQ_COOKIE.name);
        result.add(EntryParamTypeEnum.REQ_QUERY.name);
        result.add(EntryParamTypeEnum.REQ_PATH.name);
        result.add(EntryParamTypeEnum.REQ_BODY.name);
        return result;
    }

    public static List<String> respTypes() {
        List<String> result = new ArrayList<>();
        result.add(EntryParamTypeEnum.RSP_HEADER.name);
        result.add(EntryParamTypeEnum.RSP_COOKIE.name);
        result.add(EntryParamTypeEnum.RSP_BODY.name);
        return result;
    }

    public static EntryParamTypeEnum getByName(String name) {
        for (EntryParamTypeEnum entryParamTypeEnum : EntryParamTypeEnum.values()) {
            if (entryParamTypeEnum.getName().equals(name)) {
                return entryParamTypeEnum;
            }
        }
        return null;
    }
}
