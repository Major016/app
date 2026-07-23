package cn.caijiajia.htestconfig.utils;

import cn.caijiajia.htestconfig.common.resp.CommonResp;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/2/19
 **/
public class CommonRespUtil {

    private CommonRespUtil() {}

    public static<T> CommonResp<T> success(String message, T data) {
        CommonResp<T> commonResp = new CommonResp<>();
        commonResp.setCode(200);
        commonResp.setMessage(message);
        commonResp.setData(data);
        return commonResp;
    }

    public static CommonResp<String> success(String message) {
        CommonResp<String> commonResp = new CommonResp<>();
        commonResp.setCode(200);
        commonResp.setMessage(message);
        return commonResp;
    }

    public static CommonResp<String> fail(String message) {
        CommonResp<String> commonResp = new CommonResp<>();
        commonResp.setCode(1001);
        commonResp.setMessage(message);
        return commonResp;
    }

    public static CommonResp<String> error(String message) {
        CommonResp<String> commonResp = new CommonResp<>();
        commonResp.setCode(1002);
        commonResp.setMessage(message);
        return commonResp;
    }

    /**
     * GET请求成功响应，使用标准格式：code=10000, message="请求成功"
     */
    public static <T> CommonResp<T> getSuccess(T data) {
        CommonResp<T> commonResp = new CommonResp<>();
        commonResp.setCode(10000);
        commonResp.setMessage("请求成功");
        commonResp.setData(data);
        return commonResp;
    }

    public static <T> PageInfo<T> buildPageResult(List<T> list) {
        PageInfo<T> result = new PageInfo<>(list);
        if (CollectionUtils.isEmpty(list)) {
            result.setList(Collections.emptyList());
            return result;
        }
        result.setList(list);
        return result;
    }

}
