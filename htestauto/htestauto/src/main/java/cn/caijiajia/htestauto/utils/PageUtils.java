package cn.caijiajia.htestauto.utils;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * PageUtils
 *
 * @author hm
 * @date 2024/7/08
 */
@Slf4j
@UtilityClass
public class PageUtils extends PageHelper{

    /**
     * 转换成 PageInfo 将列表 List<E> list 转成 List<T> list
     *
     * @param list        列表
     * @param returnClass 返回类
     * @return {@link PageInfo}<{@link T}>
     */
    public static <T,E> PageInfo<T> convertPageResp(List<E> list, Class<T> returnClass) {
        return convertPageResp(new PageInfo<>(list), returnClass);
    }

    /**
     * 开始分页
     *
     * @param pageNum  页码
     * @param pageSize 每页显示数量
     */
    public static void startPage(Integer pageNum, Integer pageSize) {
        if (Objects.nonNull(pageNum) && Objects.nonNull(pageSize)){
            PageHelper.startPage(pageNum, pageSize, DEFAULT_COUNT);
        }
    }

    /**
     * 转换成 PageInfo 将列表 List<E> list 转成 List<T> list
     *
     * @param list        列表
     * @param returnClass 返回类
     * @param consumer    消费者
     * @return {@link PageInfo}<{@link T}>
     */
    public static <T,E> PageInfo<T> convertPageResp(List<E> list, Class<T> returnClass, BiConsumer<E,T> consumer) {
        return convertPageResp(new PageInfo<>(list), returnClass, consumer);
    }

    /**
     * 转换成 PageInfo 将列表 List<E> list 转成 List<T> list
     *
     * @param list   列表
     * @param mapper 映射器
     * @return {@link PageInfo}<{@link T}>
     */
    public static <T,E> PageInfo<T> convertPageResp(List<E> list, Function<? super E, ? extends T> mapper) {
        return convertPageResp(new PageInfo<>(list), mapper);
    }

    /**
     * 转换成 PageInfo 将列表 List<E> list 转成 List<T> list
     *
     * @param pageInfo    页面信息
     * @param returnClass 返回类
     * @return {@link PageInfo}<{@link T}>
     */
    public static <T,E> PageInfo<T> convertPageResp(PageInfo<E> pageInfo, Class<T> returnClass) {
        return convertPageResp(pageInfo,returnClass, null);
    }

    /**
     * 转换成 PageInfo 将列表 List<E> list 转成 List<T> list
     *
     * @param pageInfo    页面信息
     * @param returnClass 返回类
     * @param consumer    消费者
     * @return {@link PageInfo}<{@link T}>
     */
    public static <T,E> PageInfo<T> convertPageResp(PageInfo<E> pageInfo, Class<T> returnClass, BiConsumer<E,T> consumer) {
        return convertPageResp(pageInfo, bean -> {
            T copyBean = JavaBeanUtils.copyBean(bean, returnClass);
            if (Objects.nonNull(consumer)){
                consumer.accept(bean, copyBean);
            }
            return copyBean;
        });
    }

    /**
     * 转换成 PageInfo 将列表 List<E> list 转成 List<T> list
     *
     * @param pageInfo 页面信息
     * @param mapper   映射器
     * @return {@link PageInfo}<{@link T}>
     */
    public static <T,E> PageInfo<T> convertPageResp(PageInfo<E> pageInfo, Function<? super E, ? extends T> mapper) {
        PageInfo<T> pageResp = new PageInfo<>();
        pageResp.setTotal(pageInfo.getTotal());
        pageResp.setPageSize(pageInfo.getPageSize());
        pageResp.setPageNum(pageInfo.getPageNum());
        List<T> data = pageInfo.getList().stream()
                .map(mapper)
                .collect(Collectors.toList());
        pageResp.setList(data);
        return pageResp;
    }

    /*方法案例解析：

    PageInfo<CaseInfoDO> objectPageInfo = new PageInfo<>(caseInfoDOS);
    PageInfo<CaseInfoResp> pageResp = new PageInfo<>();
    pageResp.setTotal(objectPageInfo.getTotal());
    pageResp.setPageSize(objectPageInfo.getPageSize());
    pageResp.setPageNum(objectPageInfo.getPageNum());
    List<CaseInfoResp> data = objectPageInfo.getList().stream()
            .map(bean -> {
                CaseInfoResp resp = JavaBeanUtils.copyBean(bean, CaseInfoResp.class);
                resp.setParamKey(req.getParamKey());
                if(caseIdAndDataMap!=null&&!caseIdAndDataMap.isEmpty()){
                    CaseData caseData = caseIdAndDataMap.getOrDefault(bean.getId(), null);
                    if(caseData!=null){
                        resp.setParamValue(caseData.getParamValue());
                        resp.setValueType(caseData.getValueType());
                        resp.setValueDetail(caseData.getValueDetail());
                        resp.setEnv(caseData.getEnv());
                    }
                }
                return resp;

            }).collect(Collectors.toList());
    pageResp.setList(data);

   */
}
