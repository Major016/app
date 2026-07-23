package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.domain.TestAgent;
import cn.caijiajia.htestauto.mapper.TestAgentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/9/5 14:13
 */

@Service
@Slf4j
public class TestAgentService {

    @Autowired
    private TestAgentMapper testAgentMapper;

    public List<TestAgent> listAll() {
        return testAgentMapper.findAll();
    }

    public List<TestAgent> listAllDebug() {
        Condition<TestAgent> condition = new Condition<>(TestAgent.class);
        condition.and().andEqual(TestAgent::getGroup, 0);
        return testAgentMapper.findAllByCondition(condition);
    }

    public TestAgent getOneByGroupStatus(Integer group, Integer status) {
        Condition<TestAgent> condition = new Condition<>(TestAgent.class);
        if(group != null){
            condition.and().andEqual(TestAgent::getGroup, group);
        }
        if(status != null){
            condition.and().andEqual(TestAgent::getStatus, status);
        }
        return testAgentMapper.findOne(condition);
    }

    public void update(TestAgent testAgent) {
        testAgent.setUpdatedAt(null);
        testAgentMapper.updateByPrimaryKey(testAgent);
    }
}
