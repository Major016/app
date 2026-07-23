package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.domain.CaseData;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/5
 */
public interface CaseDataMapper extends BaseMapper<CaseData> {

    @Select("select distinct env from case_data where case_id = #{caseId}")
    List<String> getCaseEnv(@Param("caseId") Long caseId);

    /** 根据用例ID和参数key删除数据 */
    @Delete("delete from case_data where case_id = #{caseId} and param_key = #{paramKey} and env = #{env} and parent_key = #{parentKey} and param_seq = #{paramSeq}")
    void deleteByCaseIdAndParam(@Param("caseId") Long caseId, @Param("paramKey") String paramKey, @Param("env") String env, @Param("parentKey") String parentKey,@Param("paramSeq") Long paramSeq);

    @Select("select id from case_data where case_id = #{caseId} and param_key = #{paramKey} and env = #{env} and parent_key = #{parentKey} and param_seq = #{paramSeq}")
    Long getIdByCaseIdAndParam(@Param("caseId") Long caseId, @Param("paramKey") String paramKey, @Param("env") String env, @Param("parentKey") String parentKey,@Param("paramSeq") Long paramSeq);

    @Update("update case_data set param_value = null where id = #{id}")
    void updateParamValueNull(@Param("id") Long id);

}
