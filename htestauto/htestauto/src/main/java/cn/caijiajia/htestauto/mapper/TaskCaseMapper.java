package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.htestauto.domain.TaskCaseDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/21
 */
public interface TaskCaseMapper extends AppBaseMapper<TaskCaseDO> {

    List<TaskCaseDO> getByTaskId(@Param("taskId") Long taskId);

    void deleteTaskCase(@Param("taskId") Long taskId, @Param("caseIds") List<Long> caseIds);

    void deleteByCaseIds(@Param("caseIds") List<Long> caseIds);

    /** 查询用例关联的所有任务ID */
    List<Long> getTaskIdByCaseId(@Param("caseId") Long caseId);

    List<TaskCaseDO> getByTaskIdAndCaseId(@Param("taskId") Long taskId, @Param("caseId") Long caseId);


}
