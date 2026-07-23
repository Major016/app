package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.domain.RunLogDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
public interface RunLogDetailMapper extends BaseMapper<RunLogDetail> {

    @Select("select id from run_log_detail where run_log_id = #{runLogId} and type = #{type}")
    List<Long> getId(@Param("runLogId") Long runLogId, @Param("type") Integer type);
}
