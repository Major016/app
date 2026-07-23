package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.common.req.QueryAllCaseReq;
import cn.caijiajia.htestauto.common.req.QueryTaskCaseReq;
import cn.caijiajia.htestauto.common.req.UpdateCaseProjectReq;
import cn.caijiajia.htestauto.common.vo.CaseAndCaseSetInfoVO;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.CaseInfoSortDO;
import cn.caijiajia.htestauto.domain.CaseInfoTaskStatusDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/20
 */
public interface CaseInfoMapper extends AppBaseMapper<CaseInfoDO>{

    void deleteByIds(@Param("caseIds") List<Long> caseIds);

    /** 查询任务下的用例列表 */
    List<CaseInfoTaskStatusDO> getTaskCaseList(@Param("query") QueryTaskCaseReq query);

    List<CaseInfoDO> queryAllCase(@Param("query")QueryAllCaseReq query);

    List<CaseAndCaseSetInfoVO> queryAllCaseCaseSet(@Param("query")QueryAllCaseReq query);

    /** 根据ID集合查询 */
    List<CaseInfoDO> getByIds(@Param("ids") List<Long> ids);

    /** 查询流程用例下的子用例
     * @param flowCaseId 流程用例ID
     * */
    List<CaseInfoSortDO> getSubCaseSort(@Param("flowCaseId") Long flowCaseId);

    List<CaseInfoDO> getByEntityIdAndVersion(@Param("entityId") String entityId, @Param("entityVersion") String entityVersion,@Param("status") Integer status);
    List<CaseInfoDO> getByScopeId(@Param("scopeId") String scopeId);

    List<CaseInfoDO> getCaseInfosByEntity(@Param("entityId") String entityId,@Param("type") Integer type,@Param("owner") String owner);
    List<CaseInfoDO> getByIdsAndOwner(@Param("ids") List<Long> ids,@Param("owner") String owner,@Param("entityId") String entityId);

    List<CaseInfoDO> queryListByProjectId(@Param("projectId") String projectId);

    List<UpdateCaseProjectReq> getCaseProjectList();

    /** 批量更新首次维护时间：当状态为已维护或待维护，且doneAt为空时，更新为创建时间 */
    int batchUpdateDoneAtByStatus();
}
