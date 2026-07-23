package cn.caijiajia.htestauto.controller;


import cn.caijiajia.htestauto.common.req.web.AccountMacReq;
import cn.caijiajia.htestauto.common.req.web.QueryAccountInfoReq;
import cn.caijiajia.htestauto.common.resp.AccountInfoResp;
import cn.caijiajia.htestauto.common.resp.AccountMac;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.domain.ConfAccountInfo;
import cn.caijiajia.htestauto.service.AccountInfoService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author chenjincheng
 * @date 2025/3/24
 */
@RestController
@RequestMapping("/conf/account")
public class AccountInfoController {

    @Autowired
    private AccountInfoService accountInfoService;

    /**
     * 查询账号信息
     * @param req 查询条件
     * @return 账号列表
     */
    @PostMapping("/list")
    public CommonResp<PageInfo<ConfAccountInfo>> query(@RequestBody QueryAccountInfoReq req) {
        return CommonRespUtils.success(accountInfoService.query(req));
    }

    /**
     * 新增账号信息
     * @param req 账号信息
     * @return 账号id
     */
    @PostMapping("/add")
    public CommonResp<Long> add(@RequestBody ConfAccountInfo req) {
        return CommonRespUtils.success(accountInfoService.add(req));
    }

    /**
     * 修改账号信息
     * @param req 账号信息
     * @return 响应结果
     */
    @PutMapping("/update/{id}")
    public CommonResp<String> edit(@PathVariable Long id, @RequestBody ConfAccountInfo req) {
        accountInfoService.edit(id, req);
        return CommonRespUtils.success();
    }

    /**
     * 根据id查询账号信息
     * @param id 账号ID
     * @return 账号信息
     */
    @GetMapping("/{id}")
    public CommonResp<AccountInfoResp> getById(@PathVariable Long id) {
        return CommonRespUtils.success(accountInfoService.getById(id));
    }

    /**
     * 添加mac信息
     * @param id 账号ID
     * @param req mac信息
     * @return 响应结果
     */
    @PostMapping("/add/mac/{id}")
    public CommonResp<String> addMac(@PathVariable Long id, @RequestBody AccountMac req) {
        accountInfoService.addMac(id, req);
        return CommonRespUtils.success();
    }

    /**
     * 修改mac信息
     * @param id 账号ID
     * @param req mac信息
     * @return 响应结果
     */
    @PutMapping("/update/mac/{id}")
    public CommonResp<String> editMac(@PathVariable Long id, @RequestBody AccountMacReq req) {
        accountInfoService.editMac(id, req);
        return CommonRespUtils.success();
    }

    /**
     * 删除mac信息
     * @param id 账号ID
     * @return 响应结果
     */
    @PostMapping("/delete/mac/{id}")
    public CommonResp<String> deleteMac(@PathVariable Long id, @RequestBody AccountMac req) {
        accountInfoService.deleteMac(id, req);
        return CommonRespUtils.success();
    }


}
