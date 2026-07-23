package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.htestauto.common.req.detail.QueryCaseActionLogDetailReq;
import cn.caijiajia.htestauto.common.req.detail.QueryLogDetailPageBase;
import cn.caijiajia.htestauto.common.vo.detail.CaseAssertLogDetailVO;
import cn.caijiajia.htestauto.common.vo.web.OutputDetailVO;
import cn.caijiajia.htestauto.common.vo.web.StepPicAndMessageVO;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import cn.caijiajia.htestauto.domain.RunLogDetail;
import cn.caijiajia.htestauto.domain.RunLogOutputDetail;
import cn.caijiajia.htestauto.dto.ActionRunDetailResult;
import cn.caijiajia.htestauto.dto.ActionRunLogContent;
import cn.caijiajia.htestauto.dto.CaseAssertValueDetailDTO;
import cn.caijiajia.htestauto.dto.enums.CaseActionType;
import cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum;
import cn.caijiajia.htestauto.dto.enums.OutputTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.mapper.RunLogDetailMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/15
 */
@Service
@Slf4j
public class RunLogDetailService {

    @Resource
    private RunLogDetailMapper runLogDetailMapper;

    @Resource
    private HTestEngineOssService hTestEngineOssService;

    @Resource
    private OutputDetailService outputDetailService;

    public boolean logExists(Long runLogId, LogDetailTypeEnum typeEnum) {
        List<Long> ids = runLogDetailMapper.getId(runLogId, typeEnum.getCode());
        return CollectionUtils.isNotEmpty(ids);
    }

    public RunLogDetail findOneRunLogDetail(Long runLogId,Long stepId, LogDetailTypeEnum typeEnum) {
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, runLogId);
        condition.and().andEqual(RunLogDetail::getRelationId, stepId);
        condition.and().andEqual(RunLogDetail::getType, typeEnum.getCode());
        Hints<RunLogDetail> hints = new Hints<>();
        hints.addSort("id", Direction.DESC);
        //return runLogDetailMapper.findOne(condition);
        List<RunLogDetail> runLogDetails = runLogDetailMapper.findAllByConditionHints(condition, hints);
        return CollectionUtils.isNotEmpty(runLogDetails) ? runLogDetails.get(0) : null;
    }

    /** oss获取执行记录json详情
     * @param runLogId 执行记录ID
     * @param type 类型
     * @see LogDetailTypeEnum
     * @param relationId 关联ID
     * */
    public String getContentFromOss(Long runLogId, Integer type, Long relationId) {
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, runLogId);
        condition.and().andEqual(RunLogDetail::getType, type);
        if (relationId != null) {
            condition.and().andEqual(RunLogDetail::getRelationId, relationId);
        }
        RunLogDetail logDetail = runLogDetailMapper.findOne(condition);
        return hTestEngineOssService.getLogDetailContent(logDetail.getCloudKey());
    }

    public StepPicAndMessageVO getContentAndOutputFromOss(RunLogDetail logDetail) {

        if(logDetail==null){
            return null;
        }

        StepPicAndMessageVO stepPicAndMessageVO =  new StepPicAndMessageVO();

        //查询图片url
        String picUrl = hTestEngineOssService.getLogDetailContent(logDetail.getCloudKey());
        stepPicAndMessageVO.setPicUrl(picUrl);

        //查询输出
        //List<RunLogOutputDetail> outputList = outputDetailService.getOutputList(logDetail.getId());
        List<RunLogOutputDetail> outputList = outputDetailService.getOutputList(logDetail.getRunLogId(),logDetail.getRelationId());
        if(CollectionUtils.isEmpty(outputList)){
            return stepPicAndMessageVO;
        }
        List<OutputDetailVO> outputDetailVOS=new ArrayList<>();
        for (RunLogOutputDetail outputDetail : outputList) {
            OutputDetailVO output = new OutputDetailVO();
            Integer type = outputDetail.getType();
            if(OutputTypeEnum.PRINT.getCode().equals(type)){
                output.setName((outputDetail.getName()==null?"":outputDetail.getName())
                        +"："
                        +(outputDetail.getCloudKey()==null?"":outputDetail.getCloudKey()));
                output.setType(outputDetail.getType());
                outputDetailVOS.add(output);
                continue;
            }
            if(OutputTypeEnum.FILE.getCode().equals(type)){
                String fieldUrl = hTestEngineOssService.getUrl(outputDetail.getCloudKey());
                output.setName(outputDetail.getName());
                output.setType(outputDetail.getType());
                output.setFieldUrl(fieldUrl);
                outputDetailVOS.add(output);
            }

        }
        stepPicAndMessageVO.setOutput(outputDetailVOS);


        return stepPicAndMessageVO;
    }

    //反序列化操作
    public<T> List<T>  parseList(String content,Class<T> clazz){

        //可能会转化异常
        List<T> contentList=new ArrayList<>();
        try {
            //反序列化为获取列表
            contentList = JSONArray.parseArray(content, clazz);
        } catch (Exception e) {
            //出现异常反序列化为对象
            log.warn("反序列为列表异常，contents={},e={}", content, e);
            try {
                T con = JSON.parseObject(content, clazz);
                contentList.add(con);
            } catch (Exception e1) {
                log.error("反序列为对象异常，contents1={},e1={}", content, e);
//                new Throwable(e);
                throw new CjjClientException(e);
            }
        }
        return contentList;
    }


    /** 查询前后置动作的执行详情，分页 */
    public PageInfo<ActionRunDetailResult> getActionListOld(QueryCaseActionLogDetailReq req) {
        PageInfo<ActionRunDetailResult> finalResult = new PageInfo<>();

        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Integer type = CaseActionType.PRE_ACTION.getCode().equals(req.getCategory()) ?
                LogDetailTypeEnum.PRE_ACTION.getCode() : LogDetailTypeEnum.POST_ACTION.getCode();
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, req.getRunLogId());
        condition.and().andEqual(RunLogDetail::getType, type);
        List<RunLogDetail> logDetailList = runLogDetailMapper.findAllByCondition(condition);
        PageInfo<RunLogDetail> pageInfo = CommonRespUtils.buildPageResult(logDetailList);

        BeanUtils.copyProperties(pageInfo, finalResult);

        List<ActionRunDetailResult> result = new ArrayList<>();
        logDetailList.forEach(logDetail -> {
            String content = hTestEngineOssService.getLogDetailContent(logDetail.getCloudKey());
            ActionRunDetailResult actionRunDetailResult = JSON.parseObject(content, ActionRunDetailResult.class);
            actionRunDetailResult.setRunStatus(logDetail.getRunStatus());
            result.add(actionRunDetailResult);
        });
        finalResult.setList(result);
        return finalResult;
    }

    /** 查询前后置动作的执行详情，分页 */
    public PageInfo<ActionRunLogContent> getActionList(QueryCaseActionLogDetailReq req) {
        PageInfo<ActionRunLogContent> finalResult = new PageInfo<>();

//        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Integer type = CaseActionType.PRE_ACTION.getCode().equals(req.getCategory()) ?
                LogDetailTypeEnum.PRE_ACTION.getCode() : LogDetailTypeEnum.POST_ACTION.getCode();
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, req.getRunLogId());
        condition.and().andEqual(RunLogDetail::getType, type);
        List<RunLogDetail> logDetailList = runLogDetailMapper.findAllByCondition(condition);

        if(CollectionUtils.isEmpty(logDetailList)){
            return new PageInfo<>(Collections.emptyList());
        }
//        PageInfo<RunLogDetail> pageInfo = CommonRespUtils.buildPageResult(logDetailList);

//        BeanUtils.copyProperties(pageInfo, finalResult);

        //原则上一个RunLogId对应一个条数据库记录，桶里呢存储的是列表
        List<ActionRunLogContent> result=new ArrayList<>();

        logDetailList.forEach(logDetail -> {
            String contents = hTestEngineOssService.getLogDetailContent(logDetail.getCloudKey());
            //可能会转化异常
            List<ActionRunLogContent> contentList=new ArrayList<>();
            try {
                //反序列化为获取列表
                contentList = JSONArray.parseArray(contents, ActionRunLogContent.class);
            } catch (Exception e) {
                //出现异常反序列化为对象
                log.error("反序列为列表异常，contents={},e={}", contents, e);
                try {
                    ActionRunLogContent actionRunLogContent = JSON.parseObject(contents, ActionRunLogContent.class);
                    contentList.add(actionRunLogContent);
                } catch (Exception e1) {
                    log.error("反序列为对象异常，contents1={},e1={}", contents, e);
//                    new Throwable(e);
                    throw new CjjClientException(e);
                }
            }
            if(CollectionUtils.isNotEmpty(contentList)){
                //当执行状态为空时，就更新为本条logDetail的状态
                contentList.stream().filter(actionRunLogContent -> actionRunLogContent.getRunStatus() == null).forEach(actionRunLogContent -> actionRunLogContent.setRunStatus(logDetail.getRunStatus()));
                result.addAll(contentList);
            }

        });

        //分页
        List<ActionRunLogContent> limitRes = result.stream().skip((long) (req.getPageNum() - 1) * req.getPageSize()).limit(req.getPageSize()).collect(Collectors.toList());

        finalResult.setList(limitRes);
        finalResult.setTotal(result.size());
        finalResult.setPageNum(req.getPageNum());

        return finalResult;
    }

    /** 查询前后置动作的执行详情，分页 */
    public PageInfo<CaseAssertLogDetailVO> getAssertList(QueryLogDetailPageBase req) {

        PageInfo<CaseAssertLogDetailVO> finalResult = new PageInfo<>();

//        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<Integer> types = ImmutableList.of(LogDetailTypeEnum.PASS_VALUE.getCode(), LogDetailTypeEnum.CHECK_VALUE.getCode(),LogDetailTypeEnum.ASSERT.getCode());
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, req.getRunLogId());
        condition.and().andIn(RunLogDetail::getType, types);
        Hints<RunLogDetail> hints = new Hints<>();
        hints.addSort("id", Direction.ASC);
        List<RunLogDetail> logDetailList = runLogDetailMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(logDetailList)) {
            return CommonRespUtils.buildPageResult(Collections.emptyList());
        }
//        PageInfo<RunLogDetail> pageInfo = CommonRespUtils.buildPageResult(logDetailList);

//        BeanUtils.copyProperties(pageInfo, finalResult);

        List<CaseAssertLogDetailVO> result = new ArrayList<>();
        logDetailList.forEach(logDetail -> {
            String content = hTestEngineOssService.getLogDetailContent(logDetail.getCloudKey());
            //可能会转化异常
            List<CaseAssertLogDetailVO> contentList=new ArrayList<>();
            try {
                //反序列化为获取列表
                contentList = JSONArray.parseArray(content, CaseAssertLogDetailVO.class);
            } catch (Exception e) {
                //出现异常反序列化为对象
                log.error("反序列为列表异常，contents={},e={}", content, e);
                try {
                    CaseAssertLogDetailVO caseAssertLogDetailVO = JSON.parseObject(content, CaseAssertLogDetailVO.class);
                    contentList.add(caseAssertLogDetailVO);
                } catch (Exception e1) {
                    log.error("反序列为对象异常，contents1={},e1={}", content, e);
//                    new Throwable(e);
                    throw new CjjClientException(e);
                }
            }

            //当执行状态为空时，就更新为本条logDetail的状态
            contentList.stream()
                    .filter(con -> con.getRunStatus() == null)
                    .forEach(con -> {
                        con.setRunStatus(con.getSuccess() ? RunStatusEnum.SUCCESS.getCode() : RunStatusEnum.FAILED.getCode());
                    });
            contentList.stream()
                    .forEach(con -> {
                        Object expectLogicDetail = con.getExpectLogicDetail();
                        Object operatorLogicDetail = con.getOperatorLogicDetail();
                        if (expectLogicDetail != null && !String.valueOf(expectLogicDetail).equals("")) {
                            CaseAssertValueDetailDTO caseAssertValueDetailDTO = JSON.parseObject(String.valueOf(expectLogicDetail), CaseAssertValueDetailDTO.class);
                            con.setExpectLogicDetail(caseAssertValueDetailDTO);
                        }
                        if (operatorLogicDetail != null && !String.valueOf(operatorLogicDetail).equals("")) {
                            CaseAssertValueDetailDTO caseAssertValueDetailDTO = JSON.parseObject(String.valueOf(operatorLogicDetail), CaseAssertValueDetailDTO.class);
                            con.setOperatorLogicDetail(caseAssertValueDetailDTO);
                        }

                    });
            result.addAll(contentList);

            /*CaseAssertLogDetailVO assertLogDetailVO = JSON.parseObject(content, CaseAssertLogDetailVO.class);
            assertLogDetailVO.setRunStatus(logDetail.getRunStatus());
            Object expectLogicDetail = assertLogDetailVO.getExpectLogicDetail();
            Object operatorLogicDetail = assertLogDetailVO.getOperatorLogicDetail();
            if (expectLogicDetail != null && !String.valueOf(expectLogicDetail).equals("")) {
                CaseAssertValueDetailDTO caseAssertValueDetailDTO = JSON.parseObject(String.valueOf(expectLogicDetail), CaseAssertValueDetailDTO.class);
                assertLogDetailVO.setExpectLogicDetail(caseAssertValueDetailDTO);
            }
            if (operatorLogicDetail != null && !String.valueOf(operatorLogicDetail).equals("")) {
                CaseAssertValueDetailDTO caseAssertValueDetailDTO = JSON.parseObject(String.valueOf(operatorLogicDetail), CaseAssertValueDetailDTO.class);
                assertLogDetailVO.setOperatorLogicDetail(caseAssertValueDetailDTO);
            }
            result.add(assertLogDetailVO);*/
        });

        //分页
        List<CaseAssertLogDetailVO> limitRes = result.stream().skip((long) (req.getPageNum() - 1) * req.getPageSize()).limit(req.getPageSize()).collect(Collectors.toList());

        finalResult.setList(limitRes);
        finalResult.setTotal(result.size());
        finalResult.setPageNum(req.getPageNum());
        finalResult.setPageSize(req.getPageSize());
//        finalResult.setList(result);
        return finalResult;
    }


    public void fillStepRunLog(TestEntityContentVO entityContentVO,Long runLogId) {

        //查询该runLogId下，所有步骤的执行结果
        List<RunLogDetail> stepLogs = getEntityAllStepLog(runLogId, LogDetailTypeEnum.STEP_RUN_RESULT.getCode());
        if(CollectionUtils.isEmpty(stepLogs)){
            return;
        }
        List<TestSectionContentVO> sectionContentVOS = entityContentVO.getTestSectionVOList();
        //片段为空，直接返回
        if(CollectionUtils.isEmpty(sectionContentVOS)){
            return;
        }
        Map<Long, RunLogDetail> stepIdLogMap = stepLogs.stream()
                .filter(log -> log.getRelationId() != null)
                .collect(Collectors.toMap(RunLogDetail::getRelationId, Function.identity(), (k1, k2) -> k1));
        if(stepIdLogMap==null||stepIdLogMap.isEmpty()){
            return;
        }
        for(TestSectionContentVO sectionContentVO:sectionContentVOS){
            if(CollectionUtils.isEmpty(sectionContentVO.getChildren())){
                continue;
            }
            //遍历所有步骤,设置执行状态
            sectionContentVO.getChildren().stream().forEach(step->{
                RunLogDetail log = stepIdLogMap.getOrDefault(step.getId(), null);
                if(log!=null){
                    step.setRunStatus(log.getRunStatus());
                    step.setResult(log.getContent());
                }
            });

        }

    }

    public List<RunLogDetail> getEntityAllStepLog(Long runLogId, Integer type) {
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, runLogId);
        condition.and().andEqual(RunLogDetail::getType, type);
        Hints<RunLogDetail> hints = new Hints<>();
        hints.addSort("id", Direction.ASC);
        return runLogDetailMapper.findAllByConditionHints(condition,hints);
    }

    public InputStream getContentFromOss1(Long runLogId, Integer type, Long relationId) {
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, runLogId);
        condition.and().andEqual(RunLogDetail::getType, type);
        if (relationId != null) {
            condition.and().andEqual(RunLogDetail::getRelationId, relationId);
        }
        RunLogDetail logDetail = runLogDetailMapper.findOne(condition);
        return hTestEngineOssService.getLogDetailContent1(logDetail.getCloudKey());
    }
}
