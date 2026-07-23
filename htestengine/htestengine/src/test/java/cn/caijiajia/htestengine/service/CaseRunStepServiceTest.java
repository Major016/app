package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestengine.domain.CaseRunStep;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;


/**
 * @author chenxiao
 * @date 2024/3/20
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ActiveProfiles("local")
@Ignore
class CaseRunStepServiceTest {

    @Autowired
    CaseRunStepService caseRunStepService;

    @Test
    void testQuery() {
        CaseRunStep caseRunStep = caseRunStepService.getById(0L);
        Assert.assertNull(caseRunStep);
    }

}