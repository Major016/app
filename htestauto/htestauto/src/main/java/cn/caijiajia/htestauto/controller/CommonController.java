package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.appdto.ColumnInfoDTO;
import cn.caijiajia.htestauto.appdto.TestMysqlConnectResp;
import cn.caijiajia.htestauto.common.req.CommonReq;
import cn.caijiajia.htestauto.common.req.ParseSqlReq;
import cn.caijiajia.htestauto.common.req.TestMysqlConnectReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.vo.InternalOperatorLogicVO;
import cn.caijiajia.htestauto.common.vo.ParseSqlResultVO;
import cn.caijiajia.htestauto.common.vo.TestMysqlConnectResult;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import cn.caijiajia.htestauto.dto.contant.RedisKeyConstant;
import cn.caijiajia.htestauto.dto.enums.InternalOperatorLogicEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.service.RegistryAppService;
import cn.caijiajia.htestauto.utils.*;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/7
 */
@RestController
public class CommonController {

    @Resource
    private RegistryAppService registryAppService;

    @Resource
    private RedisUtils redisUtils;

    @Value("${app.env}")
    private String appEnv;

    /** 测试mysql连接，转发到htestauto sit环境 */
    @Value("${test.mysql.proxy.url}")
    private String testMysqlProxyUrl;

    /** 返回cron表达式，未来10次执行时间 */
    @PostMapping("/cron/check")
    public CommonResp<List<String>> getCronNextRunTimes(@RequestBody CommonReq req) {
        if (StringUtils.isEmpty(req.getText())) {
            return CommonRespUtils.success(new ArrayList<>());
        }
        List<Long> result = CronUtils.getNextRunTimes(req.getText());
        return CommonRespUtils.success(result.stream().map(DateTimeUtils::formatTimeStampToDatetime).collect(Collectors.toList()));
    }

    /** 获取所有应用列表 */
    @GetMapping("/all/app")
    public CommonResp<List<String>> getAllAppList() {
        return CommonRespUtils.success(registryAppService.getAllApp());
    }

    /** 解析SQL语句是否合法
     * @return 解析结果，即输入参数和输出列
     * */
    @PostMapping("/parse/sql")
    public CommonResp<ParseSqlResultVO> parseSql(@RequestBody ParseSqlReq req) {
        if (StringUtils.isBlank(req.getSql())) {
            throw new HTestAutoException("SQL不能为空!");
        }
        SqlParseUtils.grammarMysqlCheck(req.getSql());
        SqlParseUtils.multiMySqlCheck(req.getSql());
        SqlParseUtils.validateSql(req.getSql());

        ParseSqlResultVO result = new ParseSqlResultVO();
        List<String> params = SqlParseUtils.parseExecuteParamV2(req.getSql());
        List<CaseActionParamDTO> paramDTOList = new ArrayList<>(8);
        for (String param: params) {
            CaseActionParamDTO actionParamDTO = new CaseActionParamDTO();
            actionParamDTO.setParamName(param);
            paramDTOList.add(actionParamDTO);
        }
        result.setInputParam(paramDTOList);

        List<ColumnInfoDTO> columnInfoDTOList = SqlParseUtils.parseColumnList(req.getSql());
        List<CaseActionParamDTO> outputParamList = new ArrayList<>(8);
        for (ColumnInfoDTO columnInfoDTO : columnInfoDTOList) {
            CaseActionParamDTO actionParamDTO = new CaseActionParamDTO();
            actionParamDTO.setParamName(columnInfoDTO.getColumnName());
            outputParamList.add(actionParamDTO);
        }
        result.setOutputParam(outputParamList);
        return CommonRespUtils.success(result);
    }

    /** 获取内置运算符 */
    @GetMapping("/internal/operator/logic")
    public CommonResp<List<InternalOperatorLogicVO>> getInternalOperatorLogic() {
        List<InternalOperatorLogicVO> result = new ArrayList<>();
        for (InternalOperatorLogicEnum logicEnum : InternalOperatorLogicEnum.values()) {
            result.add(InternalOperatorLogicVO.builder()
                    .symbol(logicEnum.getSymbol())
                    .name(logicEnum.getName())
                    .description(logicEnum.getDescription())
                    .build());
        }
        return CommonRespUtils.success(result);
    }

    /** 获取各个执行引擎的状态 */
    @GetMapping("/engine/status")
    public CommonResp<Map<Object, Object>> getAllEngineStatus() {
        return CommonRespUtils.success(redisUtils.getMapEntry(RedisKeyConstant.ENGINE_REGISTER_KEY));
    }

    /** 移除某个engine */
    @PostMapping("/engine/remove")
    public CommonResp<String> removeEngine(@RequestParam String ip) {
        redisUtils.deleteMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, ip);
        return CommonRespUtils.success();
    }

    /** 新增某个engine */
    @PostMapping("/engine/add")
    public CommonResp<String> addEngine(@RequestParam String ip) {
        redisUtils.setMapValue(RedisKeyConstant.ENGINE_REGISTER_KEY, ip, "0");
        return CommonRespUtils.success();
    }

    /** 测试mysql连接 */
    @PostMapping("/test/mysql/connect")
    public CommonResp<TestMysqlConnectResult> testMysqlConnect(@RequestBody TestMysqlConnectReq req) {
        if (!"prod".equals(appEnv)) {
            //非prod环境，直接测试连接
            return CommonRespUtils.success(DruidUtils.testMysqlConnect(req.getDatabase(), req.getUrl(), req.getUsername(), req.getPassword()));
        } else {
            //prod环境，转发到htestauto sit，该接口
            String respText = HttpClientUtils.doPostJson(testMysqlProxyUrl, null, null, JSON.toJSONString(req));
            TestMysqlConnectResp resp = JSON.parseObject(respText, TestMysqlConnectResp.class);
            return CommonRespUtils.success(resp.getData());
        }
    }
}
