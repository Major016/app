package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestengine.domain.CaseDataAction;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author chenxiao
 * @date 2024/3/20
 */
@SpringBootTest
@RunWith(SpringRunner.class)
@ActiveProfiles("local")
@Ignore
class CaseDataActionServiceTest {

    @Autowired
    CaseDataActionService caseDataActionService;

    @Test
    void getById() {
        CaseDataAction caseDataAction = caseDataActionService.getById(0L);
        Assert.assertNull(caseDataAction);
    }
}