package cn.caijiajia.htestconfig.service;

import cn.caijiajia.htestconfig.mapper.TestMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TestService {

    @Autowired
    private TestMapper testMapper;

    public String getUserId(int userId) {
        return testMapper.simpleQuery(userId);
    }
}
