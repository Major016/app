package cn.caijiajia.htestauto.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.htestauto.domain.FlowSubCase;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
public interface FlowSubCaseMapper extends BaseMapper<FlowSubCase> {

    /** 查询流程用例下子用例最大编号 */
    Integer getMaxSort(@Param("caseId") Long caseId);

    void updateSort(FlowSubCase flowSubCase);

    void deleteByCaseIds(@Param("caseIds") List<Long> caseIds);
}
