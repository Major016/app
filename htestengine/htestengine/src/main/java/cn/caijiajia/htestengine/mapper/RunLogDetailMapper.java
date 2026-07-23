package cn.caijiajia.htestengine.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author chenxiao
 * @date 2024/3/14
 */
public interface RunLogDetailMapper extends BaseMapper<RunLogDetail> {

    @Select({
            "<script>"
                    + "select id from run_log_detail where run_log_id=#{runLogId} AND type=#{type} "
                    + "<if test='relationId != null'>"
                    + "and relation_id = #{relationId} "
                    + "</if>"
                    + "limit 0, 1"
                    + "</script>"
    })
    Long getId(@Param("runLogId") Long runLogId, @Param("type") Integer type, @Param("relationId") Long relationId);
}
