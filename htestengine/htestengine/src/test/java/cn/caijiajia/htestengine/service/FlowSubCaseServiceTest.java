package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestengine.domain.FlowSubCaseDO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author chenxiao
 * @date 2024/3/20
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ActiveProfiles("local")
@Ignore
class FlowSubCaseServiceTest {

    @Autowired
    FlowSubCaseService flowSubCaseService;

    @Test
    void getFlowSubCaseList() {
        List<FlowSubCaseDO> result = flowSubCaseService.getFlowSubCaseList(0L);
        Assert.assertTrue(CollectionUtils.isEmpty(result));
    }
}