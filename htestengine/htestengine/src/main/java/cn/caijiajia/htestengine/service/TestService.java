package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestauto.common.req.AddConfVariableReq;
import cn.caijiajia.htestengine.common.resp.CommonResp;
import cn.caijiajia.htestengine.common.vo.TestObjectVO2;
import cn.caijiajia.htestengine.utils.CommonRespUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/6/26 16:31
 **/
@Service
@Slf4j
public class TestService {

    public CommonResp test() {
        System.out.println("test");
        log.info("hello world!!!");
        return CommonResp.builder().code(200).message("test").build();
    }
    public CommonResp test02() {
        System.out.println("test");
        log.info("hello world!!!");
        return CommonResp.builder().code(200).message("test").build();
    }

    public CommonResp test03(TestObjectVO2 testObjectVO2) {
        System.out.println(JSON.toJSONString(testObjectVO2));
        System.out.println("test");
        log.info("hello world!!!");
        return CommonResp.builder().code(200).message("test").build();
    }


    public Object getMock(Long id, String name, Long age) {
        return name;
    }

    public Object postMock(Long id, String name, Long age, AddConfVariableReq req) {
        return req;
    }

    public Object putMock(Long id, String appName, String name, Long age, AddConfVariableReq req) {
        return req;
    }

    public Object delMock(Long id, String appName, String name, Long age) {
        return appName;
    }
}
