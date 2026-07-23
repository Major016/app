package cn.caijiajia.htestauto.utils;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import com.github.pagehelper.PageInfo;
import io.swagger.models.auth.In;
import org.apache.commons.collections.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
public class CommonRespUtils {

    private CommonRespUtils() {}

    public static<T> CommonResp<T> error(String message) {
        CommonResp<T> commonResp = new CommonResp<>();
        commonResp.setCode(10001);
        commonResp.setMessage(message);
        commonResp.setData(null);
        return commonResp;
    }
    public static<T> CommonResp<T> error(Integer code, String message) {
        CommonResp<T> commonResp = new CommonResp<>();
        commonResp.setCode(code);
        commonResp.setMessage(message);
        commonResp.setData(null);
        return commonResp;
    }
    public static <T> CommonResp<T> success(T data) {
        CommonResp<T> commonResp = new CommonResp<>();
        commonResp.setCode(10000);
        commonResp.setMessage("请求成功");
        commonResp.setData(data);
        return commonResp;
    }

    public static<T> CommonResp<T> success() {
        CommonResp<T> commonResp = new CommonResp<>();
        commonResp.setCode(10000);
        commonResp.setMessage("请求成功");
        commonResp.setData(null);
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
