package cn.caijiajia.htestengine.mapper;

import cn.caijiajia.htestengine.domain.CaseDataDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
public interface CaseDataMapper extends AppBaseMapper<CaseDataDO> {

    List<CaseDataDO> getByCaseId(@Param("caseId") Long caseId, @Param("env") String env);
}
