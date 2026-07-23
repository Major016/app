package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.domain.StandardMockRespData;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/5/20 16:35
 **/
public interface StandardMockRespDataMapper extends BaseMapper<StandardMockRespData> {

    @Update("update standard_mock_resp_data set param_value = null where id = #{id}")
    void updateParamValueNull(@Param("id") Long id);

}
