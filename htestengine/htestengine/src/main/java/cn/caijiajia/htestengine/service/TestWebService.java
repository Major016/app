package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.common.resp.AccountInfoResp;
import cn.caijiajia.htestauto.common.resp.AccountMac;
import cn.caijiajia.htestengine.common.req.WebCaseOutputToResult;
import cn.caijiajia.htestengine.common.req.WebCaseRunLogResult;
import cn.caijiajia.htestengine.common.req.runWebCaseReq;
import cn.caijiajia.htestengine.common.vo.ExecutePythonVO;
import cn.caijiajia.htestengine.common.vo.PythonReturnValue;
import cn.caijiajia.htestengine.configuration.Configs;
import cn.caijiajia.htestengine.core.ExecutePythonUtils;
import cn.caijiajia.htestengine.domain.ConfAccountInfo;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.mapper.AccountInfoMapper;
import cn.caijiajia.htestengine.utils.EncryptUtils;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/12 14:25
 */

@Service
@Slf4j
public class TestWebService {

    @Value("${app.env}")
    private String appEnv;

    @Value("${proxy.python.url}")
    private String proxyPythonUrl;

    @Autowired
    private Configs configs;

    @Autowired
    private RunLogDetailService runLogDetailService;

    @Autowired
    private AccountInfoMapper accountInfoMapper;

    /** python脚本文件格式，{id}_{updatedAt}_{funcName}_{paramNum} */
    private static final String PYTHON_FILE_FORMAT = "%s_%s_%s_%s";

    public void executeWebCase(runWebCaseReq req) {
        PythonReturnValue returnValue = new PythonReturnValue();

        String fileMark = String.format(PYTHON_FILE_FORMAT, req.getRunId(), System.currentTimeMillis(), "TestWeb", 2);
        log.info("executeWebCase fileMark: {}", fileMark);
        if("prod".equals(appEnv)){
            //prod环境，接口调用转发到sit
            ExecutePythonVO pythonVo = ExecutePythonVO.builder()
                    .fileMark(fileMark)
                    .codeDetail(StringUtils.isNotEmpty(req.getScript()) ? req.getScript() : configs.getTestPythonScript())
                    .params(req.getInputParam())
                    .build();
            String proxyResp = HttpClientUtils.doPostJson(proxyPythonUrl, null, null, JSON.toJSONString(pythonVo));
            returnValue = JSON.parseObject(proxyResp, PythonReturnValue.class);
        }else{
            returnValue = ExecutePythonUtils.execute(fileMark, StringUtils.isNotEmpty(req.getScript()) ? req.getScript() : configs.getTestPythonScript(), req.getInputParam(),null);
        }

    }

    public void saveWebResult(runWebCaseReq req) {
        log.info("saveWebResult, caseId: {}, runId: {}, stepId: {}", req.getCaseId(), req.getRunId(), req.getStepId());
    }

    public void saveRunLogResult(WebCaseRunLogResult result, byte[] fileBytes) {
        log.info("saveRunLogResult={},fileBytes={}", result,fileBytes);
        runLogDetailService.saveImgToOss(result, fileBytes);
    }

    public void saveOutputToResult(WebCaseOutputToResult result, byte[] fileBytes) {
        log.info("saveRunLogResult={},fileBytes={}", result,fileBytes);
        runLogDetailService.saveOutputToOss(result, fileBytes);
    }

    public AccountInfoResp getUserLoginInfo(String account, String macAddr) {
        if (StringUtils.isEmpty(account) || StringUtils.isEmpty(macAddr)) {
            throw new HTestEngineException("账号或mac地址不能为空!");
        }
        Condition<ConfAccountInfo> condition = new Condition<>(ConfAccountInfo.class);
        condition.and().andEqual(ConfAccountInfo::getAccount, account);
        ConfAccountInfo confAccountInfo = accountInfoMapper.findOne(condition);
        if (confAccountInfo == null) {
            throw new HTestEngineException("账号不存在!");
        }
        AccountInfoResp accountInfoResp = new AccountInfoResp();
        BeanUtils.copyProperties(confAccountInfo, accountInfoResp);
        List<AccountMac> macList = JSONArray.parseArray(confAccountInfo.getMac(), AccountMac.class);
        String encryptMacAddr = EncryptUtils.aesEncrypt(macAddr);
        log.info("account={},macAddr={},encryptMacAddr={}", account, macAddr, encryptMacAddr);
        List<AccountMac> filterMacList = macList.stream().filter(accountMac -> accountMac.getMacAddr().equals(encryptMacAddr)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filterMacList)) {
            throw new HTestEngineException("mac地址不匹配!");
        } else {
            accountInfoResp.setPassword(EncryptUtils.aesDecrypt(confAccountInfo.getPassword()));
            accountInfoResp.setKey(EncryptUtils.aesDecrypt(confAccountInfo.getKey()));
            return accountInfoResp;
        }
    }
}
