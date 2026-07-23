package cn.caijiajia.htestauto.mapper;

/**
 * @author chenxiao
 * @date 2024/2/20
 */
public interface AppBaseMapper<T> {

    T getById(Long id);

    void update(T t);

    void add(T t);
}
