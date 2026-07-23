package cn.caijiajia.htestauto.utils;


import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class UrlUtil {

    public static String splitPath(String url) {
        if (StringUtils.isEmpty(url)) {
            return url;
        }
        if (!url.contains("?")) {
            return url;
        }
        return url.split("\\?")[0];
    }

    public static String getContextFromUrl(String uri) {
        if (org.apache.commons.lang.StringUtils.isEmpty(uri)) {
            return "";
        }
        String context = "";
        String[] pathArray = getUrlSplitStrings(uri);
        if (pathArray.length > 0) {
            context = pathArray[0];
        }
        if (org.apache.commons.lang.StringUtils.isEmpty(context)&& pathArray.length >1){
            // 修正http://registsymrg//registrymgr/registryplus/情况下context获取为空
            context = pathArray[1];
        }
        return context;
    }

    private static String[] getUrlSplitStrings(String uri) {
        String uriExcludeSchema = uri;
        if (org.apache.commons.lang.StringUtils.contains(uri, "http://")) {
            uriExcludeSchema = org.apache.commons.lang.StringUtils.substringAfter(uri, "http://");
        }
        if (org.apache.commons.lang.StringUtils.contains(uri, "https://")) {
            uriExcludeSchema = org.apache.commons.lang.StringUtils.substringAfter(uri, "https://");
        }

        String uriExcludeSchemaAndHost = org.apache.commons.lang.StringUtils.substringAfter(uriExcludeSchema, "/");
        return uriExcludeSchemaAndHost.split("/");
    }
}
