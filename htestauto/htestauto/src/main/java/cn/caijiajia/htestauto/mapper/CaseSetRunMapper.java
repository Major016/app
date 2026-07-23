package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.domain.CaseSetRun;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @author chenjincheng
 * @date 2024/7/22
 */
public interface CaseSetRunMapper extends BaseMapper<CaseSetRun> {
    @Update({
            "<script>",
            "update case_set_run",
            "set status = #{code}",
            "where id in",
            "<foreach item='item' collection='collect' open='(' separator=',' close=')'>",
            "#{item}",
            "</foreach>",
            "</script>"
    })
    void batchUpdateStatus(@Param("collect") List<Long> collect, @Param("code") Integer code);
}
