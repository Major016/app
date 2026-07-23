package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockSceneReq;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneAndInterface;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * @author chenjincheng
 * @date 2025/4/1
 */
public interface StandardMockSceneMapper extends BaseMapper<StandardMockScene> {

    List<StandardMockSceneAndInterface> querySceneListDetail(QueryStandardMockSceneReq req);

    StandardMockSceneAndInterface querySceneById(@Param("id") Long id);
}
