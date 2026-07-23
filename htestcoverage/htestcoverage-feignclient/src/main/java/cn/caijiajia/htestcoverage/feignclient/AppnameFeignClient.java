package cn.caijiajia.htestcoverage.feignclient;

import cn.caijiajia.htestcoverage.common.ServiceConstant;
import cn.caijiajia.htestcoverage.common.req.MysqlInstanceListReq;
import cn.caijiajia.htestcoverage.common.req.SaveMysqlInstanceReq;
import cn.caijiajia.htestcoverage.common.req.UpdateMysqlInstanceReq;
import cn.caijiajia.htestcoverage.common.resp.MysqlInstanceListResp;
import cn.caijiajia.htestcoverage.common.resp.MysqlInstanceResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(value=ServiceConstant.SERVICE_NAME,path=ServiceConstant.ROOT_URL)
public interface AppnameFeignClient { // here you may need rename the class name to your app name, say MyappFeignClient

    @PostMapping("/mgr/mysql-instances")
    void mockPost(@RequestBody SaveMysqlInstanceReq saveMysqlInstanceReq);

    @DeleteMapping("/mgr/mysql-instances/{id}")
    void mockDelete(@PathVariable("id") String id);

    @PutMapping("/mgr/mysql-instances")
    void mockPut(@RequestBody UpdateMysqlInstanceReq updateMysqlInstanceReq);

    @GetMapping("/mgr/mysql-instances/{id}")
    MysqlInstanceResp mockGet(@PathVariable("id") String id);

    @GetMapping("/mgr/mysql-instances")
    MysqlInstanceListResp mockGet(MysqlInstanceListReq req);
}
