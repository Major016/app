package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestengine.domain.FlowSubCaseDO;
import cn.caijiajia.htestengine.mapper.FlowSubCaseMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Service
public class FlowSubCaseService {

    @Resource
    private FlowSubCaseMapper flowSubCaseMapper;

    public List<FlowSubCaseDO> getFlowSubCaseList(Long caseId) {
        return flowSubCaseMapper.getFlowSubCase(caseId);
    }

}
