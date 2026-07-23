package cn.caijiajia.htestcoverage.service;

import cn.caijiajia.bettercds.common.resp.PipelineHistoryResp;
import cn.caijiajia.htestcoverage.acl.bettercds.impl.BettercdsFeign;
import cn.caijiajia.htestcoverage.mapper.TestMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestService {

    @Autowired
    private TestMapper testMapper;

    @Autowired
    private BettercdsFeign bettercdsFeign;

    public String getUserId(int userId) {
        return testMapper.simpleQuery(userId);
    }

    public List<PipelineHistoryResp> feignCall(String appName, String env){
        List<PipelineHistoryResp> a = bettercdsFeign.getPipelineHistory(appName,env,"null");
        return a;
    }
}
