package cn.caijiajia.htestcoverage.controller;

import cn.caijiajia.htestcoverage.common.req.MysqlInstanceListReq;
import cn.caijiajia.htestcoverage.common.req.SaveMysqlInstanceReq;
import cn.caijiajia.htestcoverage.common.req.UpdateMysqlInstanceReq;
import cn.caijiajia.htestcoverage.common.resp.MysqlInstanceListResp;
import cn.caijiajia.htestcoverage.common.resp.MysqlInstanceResp;
import org.springframework.web.bind.annotation.*;

/**
 * template app 自己的controller
 */
@RestController
public class ApiController { // you may need rename to business related name, say UserController


    @PostMapping("/mgr/mysql-instances")
    public void mockPost(@RequestBody SaveMysqlInstanceReq saveMysqlInstanceReq) {

    }

    @DeleteMapping("/mgr/mysql-instances/{id}")
    public void mockDelete(@PathVariable("id") String id) {

    }

    @PutMapping("/mgr/mysql-instances/{id}")
    public void mockPut(@PathVariable("id") String id, @RequestBody UpdateMysqlInstanceReq updateMysqlInstanceReq) {

    }

    @GetMapping("/mgr/mysql-instances/{id}")
    public MysqlInstanceResp mockGet(@PathVariable("id") String id) {
        return null;
    }

    @GetMapping("/mgr/mysql-instances")
    public MysqlInstanceListResp mockGet(@RequestBody MysqlInstanceListReq req) {
        return null;
    }
}
