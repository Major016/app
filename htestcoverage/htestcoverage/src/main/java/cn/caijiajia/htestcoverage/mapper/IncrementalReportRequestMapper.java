package cn.caijiajia.htestcoverage.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestcoverage.common.req.QueryIncrementalDetailReq;
import cn.caijiajia.htestcoverage.common.resp.IncrementalReportResp;
import cn.caijiajia.htestcoverage.domain.IncrementalReportRequest;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface IncrementalReportRequestMapper extends BaseMapper<IncrementalReportRequest> {
    List<IncrementalReportResp> queryIncrementalReportList(QueryIncrementalDetailReq req);
}
