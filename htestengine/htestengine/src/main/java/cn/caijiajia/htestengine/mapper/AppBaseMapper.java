package cn.caijiajia.htestengine.mapper;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
public interface AppBaseMapper<T> {

    T getById(Long id);

    void update(T t);

    void add(T t);
}
