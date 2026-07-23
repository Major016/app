package cn.caijiajia.htestconfig.controller;

import cn.caijiajia.htestconfig.common.req.MysqlInstanceListReq;
import cn.caijiajia.htestconfig.common.req.SaveMysqlInstanceReq;
import cn.caijiajia.htestconfig.common.req.UpdateMysqlInstanceReq;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.common.resp.MysqlInstanceListResp;
import cn.caijiajia.htestconfig.common.resp.MysqlInstanceResp;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import org.springframework.web.bind.annotation.*;

/**
 * template app 自己的controller
 */
/**
 * 示例接口控制器（可根据业务重命名）
 */
@RestController
public class ApiController { // you may need rename to business related name, say UserController


    @PostMapping("/mgr/mysql-instances")
    public CommonResp<String> mockPost(@RequestBody SaveMysqlInstanceReq saveMysqlInstanceReq) {
        return CommonRespUtil.success("新增成功");
    }

    @DeleteMapping("/mgr/mysql-instances/{id}")
    public CommonResp<String> mockDelete(@PathVariable("id") String id) {
        return CommonRespUtil.success("删除成功");
    }

    @PutMapping("/mgr/mysql-instances/{id}")
    public CommonResp<String> mockPut(@PathVariable("id") String id, @RequestBody UpdateMysqlInstanceReq updateMysqlInstanceReq) {
        return CommonRespUtil.success("更新成功");
    }

    @GetMapping("/mgr/mysql-instances/{id}")
    public CommonResp<MysqlInstanceResp> mockGet(@PathVariable("id") String id) {
        return CommonRespUtil.success("成功", null);
    }

    @GetMapping("/mgr/mysql-instances")
    public CommonResp<MysqlInstanceListResp> mockGet(@RequestBody(required = false) MysqlInstanceListReq req) {
        return CommonRespUtil.success("成功", null);
    }
}
