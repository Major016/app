package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import cn.caijiajia.htestauto.feignclient.CaseApiDataFeignClient;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.domain.ConfFunctionDO;
import cn.caijiajia.htestengine.domain.TestAgent;
import cn.caijiajia.htestengine.domain.TestArexAgent;
import cn.caijiajia.htestengine.mapper.ConfFunctionMapper;
import cn.caijiajia.htestengine.mapper.TestAgentMapper;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/12/5 16:52
 */

@Service
@Slf4j
public class TestArexService {

    @Autowired
    private TestAgentMapper testAgentMapper;

    @Autowired
    private ConfFunctionMapper confFunctionMapper;

    @Autowired
    private CaseApiDataFeignClient caseApiDataFeignClient;

    @Autowired
    private Configs configs;

    public List<TestArexAgent> listAllTestAgent() {
        String value = configs.getPythonMode();
        if ("jython".equals(value)) {
            return ImmutableList.of();
        }
        List<TestAgent> listAll = testAgentMapper.findAll();
        List<TestArexAgent> testArexAgents = new ArrayList<>(10);
        if (CollectionUtils.isNotEmpty(listAll)) {
            TestArexAgent testArexAgent = new TestArexAgent();
            listAll.forEach(testAgent -> {
                BeanUtils.copyProperties(testAgent, testArexAgent);
                testArexAgent.setArexAgentId("1111");
                testArexAgent.setArexAgentName("name");
                testArexAgents.add(testArexAgent);
            });
            return testArexAgents;
        }
        return null;
    }

    public ConfFunctionDO paramTypeDiff(Long caseId, String env, Long id) {
        CommonResp<TestEntityContentVO> commonResp = caseApiDataFeignClient.getWebCaseData(caseId, env, 1);
        if (commonResp.getCode() == 200) {
            TestEntityContentVO data = commonResp.getData();
            List <TestSectionContentVO> testSectionVOList = data.getTestSectionVOList().stream().filter(testSectionContentVO -> "OFF".equals(testSectionContentVO.getCaseStatus())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(testSectionVOList)) {
                return null;
            }
        }

        return confFunctionMapper.getByFunctionNameTypeDiff(id);
    }


    public ConfFunctionDO paramMoreDiff(String functionName, Long id, String name) {
        List<TestAgent> listAll = testAgentMapper.findAll();
        if (CollectionUtils.isNotEmpty(listAll)) {
            log.info("11111111");
        }
        List<TestAgent> listAll2 = testAgentMapper.findAll();
        if (CollectionUtils.isNotEmpty(listAll2)) {
            return confFunctionMapper.getByFunctionName(functionName);
        }
        return confFunctionMapper.getByFunctionNameMoreDiff(functionName, id, name);
    }

    public ConfFunctionDO paramLessDiff(String functionName) {
        List<TestAgent> listAll = testAgentMapper.findAll();
        if (CollectionUtils.isNotEmpty(listAll)) {
            log.info("11111111");
        }
        return confFunctionMapper.getByFunctionNameLessDiff(functionName);
    }
}
