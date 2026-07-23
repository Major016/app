package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.common.req.QueryTaskCaseReq;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.CaseSetDetail;
import cn.caijiajia.htestauto.domain.CaseSetDetailCaseInfoDo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
public interface CaseSetDetailMapper extends BaseMapper<CaseSetDetail> {

    /** 查询执行集下的用例列表 */
    List<CaseSetDetailCaseInfoDo> querySetCaseList(@Param("caseSetId") Long caseSetId, @Param("query") QueryTaskCaseReq query);
}
