package cn.caijiajia.htestauto.service;


import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.web.AccountMacReq;
import cn.caijiajia.htestauto.common.req.web.QueryAccountInfoReq;
import cn.caijiajia.htestauto.common.resp.AccountInfoResp;
import cn.caijiajia.htestauto.common.resp.AccountMac;
import cn.caijiajia.htestauto.domain.ConfAccountInfo;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.AccountInfoMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import com.alibaba.fastjson.JSONArray;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author chenjincheng
 * @date 2025/3/24
 */
@Service
public class AccountInfoService {

    @Autowired
    private AccountInfoMapper accountInfoMapper;

    @Autowired
    private InnerSsoCacheService innerSsoCacheService;

    public PageInfo<ConfAccountInfo> query(QueryAccountInfoReq req) {
        Condition<ConfAccountInfo> condition = new Condition<>(ConfAccountInfo.class);
        if (StringUtils.isNotEmpty(req.getAccount())) {
            condition.and().andLike(ConfAccountInfo::getAccount, "%" + req.getAccount() + "%");
        }
        if (StringUtils.isNotEmpty(req.getOwner())) {
            condition.and().andEqual(ConfAccountInfo::getOwner, req.getOwner());
        }
        if (StringUtils.isNotEmpty(req.getOrg())) {
            condition.and().andEqual(ConfAccountInfo::getOrg, req.getOrg());
        }
        Hints<ConfAccountInfo> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);

        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<ConfAccountInfo> confAccountInfoList = accountInfoMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtils.buildPageResult(confAccountInfoList);
    }

    public ConfAccountInfo getByAccount(String account) {
        Condition<ConfAccountInfo> condition = new Condition<>(ConfAccountInfo.class);
        condition.and().andEqual(ConfAccountInfo::getAccount, account);
        return accountInfoMapper.findOne(condition);
    }

    public Long add(ConfAccountInfo req) {
        if (StringUtils.isEmpty(req.getAccount())) {
            throw new HTestAutoException("账号不能为空!");
        }
        // 判断账号是否存在
        ConfAccountInfo accountInfo = getByAccount(req.getAccount());
        if (accountInfo != null) {
            throw new HTestAutoException("账号已存在!");
        }
        ConfAccountInfo newAccountInfo = new ConfAccountInfo();
        BeanUtils.copyProperties(req, newAccountInfo);
        newAccountInfo.setPassword(EncryptUtils.aesEncrypt(req.getPassword()));
        newAccountInfo.setKey(EncryptUtils.aesEncrypt(req.getKey()));

        if (StringUtils.isNotEmpty(req.getMac())) {
            // 默认添加为本人笔记本
            AccountMac accountMac = new AccountMac();
            accountMac.setMacName("本人笔记本");
            accountMac.setMacAddr(EncryptUtils.aesEncrypt(req.getMac()));
            newAccountInfo.setMac(JSONArray.toJSONString(ImmutableList.of(accountMac)));
        } else {
            throw new HTestAutoException("Mac地址不能为空!");
        }
        newAccountInfo.setOwner(req.getOwner());
        newAccountInfo.setOrg(innerSsoCacheService.getOrgByCommonName(req.getOwner()));
        newAccountInfo.setCreatedBy(ParameterThreadLocal.getName());
        newAccountInfo.setUpdatedBy(ParameterThreadLocal.getName());
        accountInfoMapper.save(newAccountInfo);
        return newAccountInfo.getId();
    }


    public void edit(Long id, ConfAccountInfo req) {
        if (id == null) {
            throw new HTestAutoException("id不能为空!");
        }
        ConfAccountInfo accountInfo = accountInfoMapper.findByPrimaryKey(id);
        if (!accountInfo.getOwner().equals(ParameterThreadLocal.getName())) {
            throw new HTestAutoException("您没有权限修改该账号!");
        }
        // if (StringUtils.isEmpty(req.getPassword()) || StringUtils.isEmpty(req.getKey())) {
        // throw new HTestAutoException("密码和密钥不能为空!");
        // }

        if (StringUtils.isNotEmpty(req.getPassword())) {
            if (accountInfo.getPassword().equals(req.getPassword())) {
                throw new HTestAutoException("密码不能与原密码相同!");
            } else {
                accountInfo.setPassword(EncryptUtils.aesEncrypt(req.getPassword()));
            }
        }

        if (StringUtils.isNotEmpty(req.getKey())) {
            if (accountInfo.getKey().equals(req.getKey())) {
                throw new HTestAutoException("密钥不能与原密钥相同!");
            } else {
                accountInfo.setKey(EncryptUtils.aesEncrypt(req.getKey()));
            }
        }
        accountInfo.setUpdatedBy(ParameterThreadLocal.getName());
        accountInfo.setUpdatedAt(null);
        accountInfo.setMac(null);
        accountInfoMapper.updateByPrimaryKey(accountInfo);
    }

    public AccountInfoResp getById(Long id) {
        ConfAccountInfo accountInfo = accountInfoMapper.findByPrimaryKey(id);
        AccountInfoResp result = new AccountInfoResp();
        if (accountInfo != null) {
            BeanUtils.copyProperties(accountInfo, result);
            if (StringUtils.isNotEmpty(accountInfo.getMac())) {
                List<AccountMac> macList = JSONArray.parseArray(accountInfo.getMac(), AccountMac.class);
                List<AccountMac> newMacList = macList.stream()
                        .map(accountMac -> {
                            String decryptAddr = EncryptUtils.aesDecrypt(accountMac.getMacAddr());
                            String maskedAddr = decryptAddr.substring(0, 2) + "*********" + decryptAddr.substring(decryptAddr.length() - 2);
                            // 创建新的AccountMac对象
                            AccountMac newAccountMac = new AccountMac();
                            newAccountMac.setMacAddr(maskedAddr);
                            newAccountMac.setMacName(accountMac.getMacName());
                            return newAccountMac;
                        })
                        .collect(Collectors.toList());
                result.setMacList(newMacList);
            }
        }
        return result;
    }

    public void addMac(Long id, AccountMac req) {
        if (Objects.isNull(req)) {
            throw new HTestAutoException("mac不能为空!");
        }
        ConfAccountInfo accountInfo = accountInfoMapper.findByPrimaryKey(id);
        if (Objects.isNull(accountInfo)) {
            throw new HTestAutoException("账号不存在!");
        }
        if (!accountInfo.getOwner().equals(ParameterThreadLocal.getName())) {
            throw new HTestAutoException("您没有权限修改!");
        }
        if (StringUtils.isNotEmpty(accountInfo.getMac())) {
            List<AccountMac> macList = JSONArray.parseArray(accountInfo.getMac(), AccountMac.class);
            if (macList.stream().anyMatch(accountMac -> accountMac.getMacName().equals(req.getMacName()))) {
                throw new HTestAutoException("设备名称已存在!");
            } else {
                // 添加mac地址
                String macAddr = EncryptUtils.aesEncrypt(req.getMacAddr());
                AccountMac accountMac = new AccountMac();
                accountMac.setMacAddr(macAddr);
                accountMac.setMacName(req.getMacName());
                macList.add(accountMac);
                accountInfo.setMac(JSONArray.toJSONString(macList));
                accountInfo.setUpdatedBy(ParameterThreadLocal.getName());
                accountInfo.setUpdatedAt(null);
                accountInfoMapper.updateByPrimaryKey(accountInfo);
            }
        }

    }

    public void editMac(Long id, @RequestBody AccountMacReq req) {
        ConfAccountInfo accountInfo = accountInfoMapper.findByPrimaryKey(id);
        if (Objects.isNull(accountInfo)) {
            throw new HTestAutoException("账号不存在!");
        }
        if (!accountInfo.getOwner().equals(ParameterThreadLocal.getName())) {
            throw new HTestAutoException("您没有权限修改!");
        }
        List<AccountMac> macList = JSONArray.parseArray(accountInfo.getMac(), AccountMac.class);
        List<AccountMac> newMacList = macList.stream().map(accountMac -> {
            AccountMac newAccountMac = new AccountMac();
            BeanUtils.copyProperties(accountMac, newAccountMac);
            if (accountMac.getMacName().equals(req.getOldMacName()) && !accountMac.getMacAddr().contains("*********")) {
                // 判断macAddr是否包含*********
                newAccountMac.setMacName(req.getMacName());
                newAccountMac.setMacAddr(EncryptUtils.aesEncrypt(req.getMacAddr()));
            }
            return newAccountMac;
        }).collect(Collectors.toList());

        accountInfo.setMac(JSONArray.toJSONString(newMacList));
        accountInfo.setUpdatedBy(ParameterThreadLocal.getName());
        accountInfo.setUpdatedAt(null);
        accountInfoMapper.updateByPrimaryKey(accountInfo);
    }


    public void deleteMac(Long id, @RequestBody AccountMac req) {
        ConfAccountInfo accountInfo = accountInfoMapper.findByPrimaryKey(id);
        if (Objects.isNull(accountInfo)) {
            throw new HTestAutoException("账号不存在!");
        }
        if (!accountInfo.getOwner().equals(ParameterThreadLocal.getName())) {
            throw new HTestAutoException("您没有权限修改!");
        }
        List<AccountMac> macList = JSONArray.parseArray(accountInfo.getMac(), AccountMac.class);
        List<AccountMac> newMacList = new ArrayList<>();
        macList.forEach(accountMac -> {
            if (!accountMac.getMacName().equals(req.getMacName())) {
                newMacList.add(accountMac);
            }
        });
        if (CollectionUtils.isEmpty(newMacList)) {
            throw new HTestAutoException("mac地址至少保留一条");
        }

        accountInfo.setMac(JSONArray.toJSONString(newMacList));
        accountInfo.setUpdatedBy(ParameterThreadLocal.getName());
        accountInfo.setUpdatedAt(null);
        accountInfoMapper.updateByPrimaryKey(accountInfo);
    }
}
