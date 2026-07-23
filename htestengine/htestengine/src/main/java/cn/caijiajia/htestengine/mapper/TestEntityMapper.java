package cn.caijiajia.htestengine.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestengine.domain.TestEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
public interface TestEntityMapper extends BaseMapper<TestEntity> {

    /** 根据类型、key、version查询，只查询基本字段 */
    @Select({
            "<script>"
                    + "select `id`, `type`, `key`, `name`, `version`, `path`, `status`, `method`, `app_name` as appName from test_entity where type=#{type} and `key`=#{key}"
                    + "<if test='version != null'>"
                    + "and version = #{version} "
                    + "</if>"
                    + "limit 0, 1"
                    + "</script>"
    })
    TestEntity queryBaseInfo(@Param("type") Integer type, @Param("key") String key, @Param("version") String version);

}
