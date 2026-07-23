package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestengine.domain.CaseDataDO;
import cn.caijiajia.htestengine.mapper.CaseDataMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Service
public class CaseDataService {

    @Resource
    private CaseDataMapper caseDataMapper;

    /** 查询用例指定环境的所有参数 */
    public List<CaseDataDO> getCaseData(Long caseId, String env) {
        return caseDataMapper.getByCaseId(caseId, env);
    }

}
