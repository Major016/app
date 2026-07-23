package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.domain.MockChangeLog;
import cn.caijiajia.htestauto.dto.enums.MockChangeTypeEnum;
import cn.caijiajia.htestauto.mapper.MockChangeLogMapper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/6/25 17:48
 **/
@Service
@Slf4j
public class MockChangeLogService {


    @Resource
    private MockChangeLogMapper mockChangeLogMapper;

    public void saveMockChangeLog(Long sceneId,String type,String mockRuleDetailBefore, String mockRuleDetailAfter) {
        MockChangeLog changeLog =new MockChangeLog();
        changeLog.setSceneId(sceneId);
        changeLog.setChangeType(type);
        changeLog.setBeforeValue(mockRuleDetailBefore);
        changeLog.setAfterValue(mockRuleDetailAfter);
        changeLog.setCreatedBy(ParameterThreadLocal.getName());
        changeLog.setUpdatedBy(ParameterThreadLocal.getName());
        mockChangeLogMapper.save(changeLog);
    }
}
