package cn.caijiajia.htestengine.mapper;

import cn.caijiajia.htestengine.domain.FlowSubCaseDO;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
public interface FlowSubCaseMapper extends AppBaseMapper<FlowSubCaseDO> {

    /** 查询流程用例下的子用例 */
    List<FlowSubCaseDO> getFlowSubCase(Long caseId);
}
