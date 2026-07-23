package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.htestauto.common.req.QueryTaskCaseRunReq;
import cn.caijiajia.htestauto.common.vo.TaskCaseRunVO;
import cn.caijiajia.htestauto.domain.TaskCaseRunDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/26
 */
public interface TaskCaseRunMapper extends AppBaseMapper<TaskCaseRunDO> {

    /** 查询最新执行记录，支持根据用例信息查询 */
    List<TaskCaseRunDO> getByIds(@Param("ids") List<Long> ids);

    /** 根据任务ID和用例ID集合查询 */
    List<TaskCaseRunDO> getByTaskIdAndCaseIds(@Param("taskId") Long taskId, @Param("caseTypes") List<Integer> caseTypes,
                                              @Param("caseIds") List<Long> caseIds);

    /** 根据任务ID和用例ID集合查询 */
    TaskCaseRunDO getByTaskIdAndCaseId(@Param("taskId") Long taskId, @Param("caseId") Long caseId,
                                       @Param("env") String env);

    /** 查询最新执行记录，支持根据用例信息查询 */
    List<TaskCaseRunVO> queryWithCase(@Param("req") QueryTaskCaseRunReq query);

    /** 根据任务ID和用例ID删除 */
    void deleteByTaskIdAndCaseId(@Param("taskId") Long taskId, @Param("caseId") Long caseId);

    void deleteByCaseIds(@Param("caseIds") List<Long> caseIds);

    List<TaskCaseRunDO> getByCaseId(@Param("caseId") Long caseId);


    /** 根据任务ID和用例ID集合查询 */
    List<TaskCaseRunDO> getByTaskIds(@Param("taskIds") List<Long> taskIds);

    List<TaskCaseRunDO> getByTaskId(@Param("taskId") Long taskId);

}
