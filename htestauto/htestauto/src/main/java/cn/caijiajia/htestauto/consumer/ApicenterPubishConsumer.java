package cn.caijiajia.htestauto.consumer;

import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.dto.api.change.ApiDiffReportDetailDto;
//import cn.caijiajia.apicenter.common.dto.ApiDiffReportDetailDto;
import cn.caijiajia.htestauto.dto.api.OpType;
import cn.caijiajia.htestauto.dto.api.change.ApiDiffType;
import cn.caijiajia.htestauto.dto.api.change.VsGoalType;
import cn.caijiajia.htestauto.service.ApiChangeNoticeService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/24 18:12
 **/
@Component
@Slf4j
public class ApicenterPubishConsumer {

    @Resource
    private ApiChangeNoticeService apiChangeNoticeService;

    @Resource
    private Configs configs;

    public void onMessage(@Payload String message) {

        log.info("ApicenterPubishConsumer->message={}", message);

        try{
            ApiDiffReportDetailDto apiDiffReportDetailDto = JSON.parseObject(message, ApiDiffReportDetailDto.class);
            log.info("apiDiffReportDetailDto={}", JSON.toJSONString(apiDiffReportDetailDto));
            if(configs.getPublishConsumerHandle()==1){
                apiChangeNoticeService.handlePubish(apiDiffReportDetailDto);
                return;
            }
            log.info("未开启版本发布消息处理开关");
        }catch (Exception e){
            log.error("版本发布消息处理出错了,{}", e);
        }
        
    }
    public static void main(String[] args) {

        String message = "{\n" +
                "  \"vsGoal\": \"ONLINE\",\n" +
                "  \"reportId\": \"DF_collectionmeasure_251030185845\",\n" +
                "  \"method\": \"GET\",\n" +
                "  \"apiJson\": \"{\\\"apiId\\\":\\\"e11502e8\\\",\\\"apiMd5\\\":\\\"e11502e8\\\",\\\"apiName\\\":\\\"奖惩员工查询\\\",\\\"chgType\\\":\\\"NONE\\\",\\\"context\\\":\\\"collectionmeasure\\\",\\\"controller\\\":\\\"奖惩\\\",\\\"errCodeList\\\":[],\\\"method\\\":\\\"GET\\\",\\\"operationId\\\":\\\"collectionmeasure.BehaviorController.queryUserInfo(..)\\\",\\\"paths\\\":[],\\\"query\\\":[{\\\"in\\\":\\\"query\\\",\\\"name\\\":\\\"employeeNo\\\",\\\"required\\\":true,\\\"type\\\":\\\"string\\\"},{\\\"format\\\":\\\"\\\",\\\"in\\\":\\\"query\\\",\\\"name\\\":\\\"dealDate\\\",\\\"required\\\":true,\\\"type\\\":\\\"date-time\\\"},{\\\"in\\\":\\\"query\\\",\\\"name\\\":\\\"tenantCode\\\",\\\"type\\\":\\\"string\\\"}],\\\"responses\\\":[{\\\"code\\\":200,\\\"headers\\\":[],\\\"mediaType\\\":\\\"application/json\\\",\\\"message\\\":\\\"成功\\\",\\\"schema\\\":{\\\"description\\\":\\\"根节点\\\",\\\"name\\\":\\\"ROOT\\\",\\\"parameters\\\":[{\\\"format\\\":\\\"\\\",\\\"name\\\":\\\"code\\\",\\\"type\\\":\\\"integer\\\"},{\\\"name\\\":\\\"message\\\",\\\"type\\\":\\\"string\\\"},{\\\"children\\\":[{\\\"children\\\":[{\\\"description\\\":\\\"员工工号：老，前端还在用\\\",\\\"name\\\":\\\"employeeNo\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"员工工号：保持和绩效宽表命名一致，用于反射获取\\\",\\\"name\\\":\\\"employeeNumber\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"员工队列\\\",\\\"name\\\":\\\"queueName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"员工姓名\\\",\\\"name\\\":\\\"realName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"用户账号\\\",\\\"name\\\":\\\"userName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"主任所在机构名称\\\",\\\"name\\\":\\\"directorDeptName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"作业标签\\\",\\\"name\\\":\\\"jobLabel\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"职场\\\",\\\"name\\\":\\\"jobMarket\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"主任\\\",\\\"name\\\":\\\"director\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"主管\\\",\\\"name\\\":\\\"supervisor\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"城市负责人\\\",\\\"name\\\":\\\"headOfTheCity\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"模块\\\",\\\"name\\\":\\\"module\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"人员类型\\\",\\\"name\\\":\\\"userType\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"绩效标识\\\",\\\"name\\\":\\\"specialTag\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"人员状态\\\",\\\"name\\\":\\\"userStatus\\\",\\\"type\\\":\\\"string\\\"}],\\\"isItems\\\":true,\\\"name\\\":\\\"ITEMS\\\",\\\"ref\\\":\\\"#/components/schemas/cn.caijiajia.collectionmeasure.dto.resp.QueryUserInfoResp\\\",\\\"type\\\":\\\"object\\\"}],\\\"name\\\":\\\"data\\\",\\\"type\\\":\\\"array\\\"}],\\\"ref\\\":\\\"#/components/schemas/cn.caijiajia.collectionmeasure.dto.resp$java.util$cn.caijiajia.collectionmeasure.dto.resp.CommonResult<List<QueryUserInfoResp>>\\\",\\\"type\\\":\\\"object\\\"}}],\\\"url\\\":\\\"/collectionmeasure/behavior/queryUserInfo\\\"}\",\n" +
                "  \"apiVsJson\": \"{\\\"apiId\\\":\\\"e11502e8\\\",\\\"apiLevel\\\":\\\"C\\\",\\\"apiMd5\\\":\\\"e11502e8\\\",\\\"apiName\\\":\\\"奖惩员工查询\\\",\\\"apiNote\\\":\\\"奖惩员工查询\\\",\\\"apiStatus\\\":\\\"ONLINE\\\",\\\"apiVersion\\\":\\\"V1.0\\\",\\\"chgType\\\":\\\"NONE\\\",\\\"context\\\":\\\"collectionmeasure\\\",\\\"controller\\\":\\\"奖惩\\\",\\\"cookies\\\":[],\\\"createdAt\\\":\\\"2024-07-22T19:18:10\\\",\\\"createdBy\\\":\\\"史建鹏\\\",\\\"errCodeList\\\":[],\\\"folderId\\\":1199,\\\"folderName\\\":\\\"奖惩\\\",\\\"gwExpr\\\":\\\"^/collectionmeasure/behavior/queryUserInfo$\\\",\\\"headers\\\":[],\\\"id\\\":70147,\\\"method\\\":\\\"GET\\\",\\\"operationId\\\":\\\"collectionmeasure.BehaviorController.queryUserInfo(..)\\\",\\\"paths\\\":[],\\\"query\\\":[{\\\"in\\\":\\\"query\\\",\\\"name\\\":\\\"employeeNo\\\",\\\"required\\\":true,\\\"type\\\":\\\"string\\\"},{\\\"format\\\":\\\"\\\",\\\"in\\\":\\\"query\\\",\\\"name\\\":\\\"dealDate\\\",\\\"required\\\":true,\\\"type\\\":\\\"date-time\\\"}],\\\"respHeaders\\\":[],\\\"responses\\\":[{\\\"code\\\":200,\\\"headers\\\":[],\\\"mediaType\\\":\\\"application/json\\\",\\\"message\\\":\\\"成功\\\",\\\"respId\\\":\\\"6639c3b9\\\",\\\"schema\\\":{\\\"description\\\":\\\"根节点\\\",\\\"name\\\":\\\"ROOT\\\",\\\"parameters\\\":[{\\\"format\\\":\\\"\\\",\\\"name\\\":\\\"code\\\",\\\"type\\\":\\\"integer\\\"},{\\\"name\\\":\\\"message\\\",\\\"type\\\":\\\"string\\\"},{\\\"children\\\":[{\\\"children\\\":[{\\\"description\\\":\\\"员工工号：老，前端还在用\\\",\\\"name\\\":\\\"employeeNo\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"员工工号：保持和绩效宽表命名一致，用于反射获取\\\",\\\"name\\\":\\\"employeeNumber\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"员工队列\\\",\\\"name\\\":\\\"queueName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"员工姓名\\\",\\\"name\\\":\\\"realName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"用户账号\\\",\\\"name\\\":\\\"userName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"主任所在机构名称\\\",\\\"name\\\":\\\"directorDeptName\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"作业标签\\\",\\\"name\\\":\\\"jobLabel\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"职场\\\",\\\"name\\\":\\\"jobMarket\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"主任\\\",\\\"name\\\":\\\"director\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"主管\\\",\\\"name\\\":\\\"supervisor\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"城市负责人\\\",\\\"name\\\":\\\"headOfTheCity\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"模块\\\",\\\"name\\\":\\\"module\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"人员类型\\\",\\\"name\\\":\\\"userType\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"绩效标识\\\",\\\"name\\\":\\\"specialTag\\\",\\\"type\\\":\\\"string\\\"},{\\\"description\\\":\\\"人员状态\\\",\\\"name\\\":\\\"userStatus\\\",\\\"type\\\":\\\"string\\\"}],\\\"isItems\\\":true,\\\"name\\\":\\\"ITEMS\\\",\\\"ref\\\":\\\"#/components/schemas/cn.caijiajia.collectionmeasure.dto.resp.QueryUserInfoResp\\\",\\\"type\\\":\\\"object\\\"}],\\\"name\\\":\\\"data\\\",\\\"type\\\":\\\"array\\\"}],\\\"ref\\\":\\\"#/components/schemas/cn.caijiajia.collectionmeasure.dto.resp$java.util$cn.caijiajia.collectionmeasure.dto.resp.CommonResult<List<QueryUserInfoResp>>\\\",\\\"type\\\":\\\"object\\\"}}],\\\"taskNo\\\":\\\"TASK-SWAGGER\\\",\\\"upMode\\\":\\\"AUTO\\\",\\\"updatedAt\\\":\\\"2024-07-23T15:47:06\\\",\\\"updatedBy\\\":\\\"史建鹏\\\",\\\"url\\\":\\\"/collectionmeasure/behavior/queryUserInfo\\\"}\",\n" +
                "  \"diffType\": \"NON_BREAKING\",\n" +
                "  \"vsPhase\": \"ONLINE\",\n" +
                "  \"url\": \"/collectionmeasure/behavior/queryUserInfo\",\n" +
                "  \"apiVsVersion\": \"V1.0\",\n" +
                "  \"dsLoss\": true,\n" +
                "  \"createdAt\": [\n" +
                "    2025,\n" +
                "    10,\n" +
                "    30,\n" +
                "    18,\n" +
                "    58,\n" +
                "    45,\n" +
                "    73217678\n" +
                "  ],\n" +
                "  \"context\": \"collectionmeasure\",\n" +
                "  \"operationId\": \"collectionmeasure.BehaviorController.queryUserInfo(..)\",\n" +
                "  \"dsVersion\": \"V1.1\",\n" +
                "  \"id\": 656943,\n" +
                "  \"apiId\": \"e11502e8\"\n" +
                "}";

        System.out.println( message);
        ApiDiffReportDetailDto apiDiffReportDetailDto = JSON.parseObject(message, ApiDiffReportDetailDto.class);

        System.out.println(apiDiffReportDetailDto.getDsLoss());
        if(apiDiffReportDetailDto.getDsLoss().equals(false)){
            System.out.println(1);
        }

        //缺少设计，htestauto不做处理 true
        if(Boolean.FALSE.equals(apiDiffReportDetailDto.getDsLoss())){
            System.out.println(Boolean.FALSE);
        }
        if(Boolean.TRUE.equals(apiDiffReportDetailDto.getDsLoss())){
            System.out.println(Boolean.TRUE);
        }
        //缺少设计，htestauto不做处理 true
        if(apiDiffReportDetailDto.getDsLoss()==null||Boolean.TRUE.equals(apiDiffReportDetailDto.getDsLoss())){
            System.out.println("true:"+apiDiffReportDetailDto.getDsLoss());
        }

        //非设计变更，htestauto不做处理
        if(ApiDiffType.getDesignChangeTypes().contains(apiDiffReportDetailDto.getDiffType())){
            System.out.println(apiDiffReportDetailDto.getDiffType());
        }

        System.out.println(apiDiffReportDetailDto.getDsLoss());


        System.out.println(JSON.toJSONString(apiDiffReportDetailDto));
        JSONObject jsonObject = JSON.parseObject(message);
        String apiJson = "{\"vsGoal\":\"ONLINE\",\"reportId\":\"DF_htestengine_240913174058\"}";
        ApiDiffReportDetailDto dto = JSONObject.parseObject(apiJson, ApiDiffReportDetailDto.class);



        System.out.println(JSON.parseObject("\"DESIGN\"", VsGoalType.class));
        String op="{ \"op\": \"ADD\"}";
        System.out.println(JSON.parseObject(op, OpType.class));


        System.out.println(jsonObject.get("vsGoal"));
        jsonObject.remove("vsGoal");
        jsonObject.remove("vsPhase");
        jsonObject.remove("diffType");

        String jsonString = JSON.toJSONString(jsonObject);



    }

}
