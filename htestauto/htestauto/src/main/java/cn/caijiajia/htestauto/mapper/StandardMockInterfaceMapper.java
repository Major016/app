package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockInterfaceReq;
import cn.caijiajia.htestauto.common.resp.StandardMockInterfaceAndApp;
import cn.caijiajia.htestauto.domain.StandardMockInterface;

import java.util.List;

/**
 * @author chenjincheng
 * @date 2025/4/1
 */
public interface StandardMockInterfaceMapper extends BaseMapper<StandardMockInterface> {

    /**
     * 查询接口列表详情
     * @param req 查询请求参数
     * @return 接口列表详情
     */
    List<StandardMockInterfaceAndApp> queryInterfaceListDetail(QueryStandardMockInterfaceReq req);

}
