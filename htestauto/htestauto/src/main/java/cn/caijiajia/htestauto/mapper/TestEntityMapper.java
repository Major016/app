package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.common.req.QueryTaskCaseReq;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.TestEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/30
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


    /** 根据类型、key、version计数 */
    @Select({
            "<script>"
                    + "select count(*) from test_entity where type=#{type} and `key`=#{key}"
                    + "<if test='version != null'>"
                    + "and version = #{version} "
                    + "</if>"
                    + "</script>"
    })
    int getCount(@Param("type") Integer type, @Param("key") String key, @Param("version") String version);

    /** 根据类型、key、version计数 */
    @Select({
            "<script>"
                    + "select *,`app_name` as appName, `scope_id` as scope_id,`script_type` as scriptType,`exec_engine` as execEngine,"
                    + "`created_by` as createdBy,`updated_by` as updatedBy,"
                    +" `created_at` as createdAt ,`updated_at` as updatedAt"
                    + " from test_entity where type=#{type} and `key`=#{key}"
                    + "<if test='version != null'>"
                    + "and version = #{version} "
                    + "</if>"
                    + "</script>"
    })
    List<TestEntity> getTestEntityByKey(@Param("type") Integer type, @Param("key") String key, @Param("version") String version);

}
