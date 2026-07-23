package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.htestauto.dto.enums.LogDetailTypeEnum;
import cn.caijiajia.htestauto.dto.enums.OutputTypeEnum;
import cn.caijiajia.htestauto.dto.enums.RunStatusEnum;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import cn.caijiajia.htestengine.common.req.WebCaseOutputToResult;
import cn.caijiajia.htestengine.common.req.WebCaseRunLogResult;
import cn.caijiajia.htestengine.domain.CaseRunStep;
import cn.caijiajia.htestengine.domain.RunLogDetail;
import cn.caijiajia.htestengine.domain.RunLogOutputDetail;
import cn.caijiajia.htestengine.dto.ActionRunLogContentDTO;
import cn.caijiajia.htestengine.mapper.RunLogDetailMapper;
import cn.caijiajia.htestengine.mapper.RunLogOutputDetailMapper;
import cn.caijiajia.htestengine.oss.OssRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;


import javax.annotation.Resource;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * @author chenxiao
 * @date 2024/3/14
 */
@Service
@Slf4j
public class RunLogDetailService {

    /** json内容上传到oss，文件名格式：{runLogId}_{type}_{时间戳} */
    private static final String FILE_PATH_FORMAT = "%s_%s_%s.json";
    private static final String FILE_PATH_FORMAT_2 = "%s_%s_%s";

    /** 图片上传到oss，文件名格式：{runLogId}_{type}_{时间戳} */
    private static final String IMG_PATH_FORMAT = "%s_%s_%s.png";

    /** 图片上传到oss，文件名格式：{runLogId}_{stepId}_{时间戳} */
    private static final String FILE_PATH_FORMAT_STEP = "%s_%s_%s.%s";

    @Resource
    private RunLogDetailMapper runLogDetailMapper;

    @Resource
    private OssStorageService ossStorageService;

    @Resource
    private OssRepository ossRepository;

    @Resource
    private CaseRunStepService caseRunStepService;

    @Resource
    private RunLogOutputDetailMapper outputDetailMapper;

    /** 只查询主键ID
     * @param runLogId 执行记录ID
     * @param typeEnum 类型
     * @param relationId 关联ID
     * */
    public Long getIdByRunLogId(Long runLogId, LogDetailTypeEnum typeEnum, Long relationId) {
        return runLogDetailMapper.getId(runLogId, typeEnum.getCode(), relationId);
    }

    /** 保存content json数据到oss
     * @param runLogId 执行记录ID
     * @param typeEnum 类型
     * @param relationId 关联ID，前后置动作ID，或者传值检查点ID
     * @param runStatus 执行状态
     * @param content json文件内容
     * */
    @Async("saveLogDetailOss")
    public void saveContentToOss(Long runLogId, LogDetailTypeEnum typeEnum, Long relationId, Integer runStatus,
                                 String content) {
        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setRunLogId(runLogId);
        logDetail.setType(typeEnum.getCode());
        logDetail.setRelationId(relationId);
        logDetail.setRunStatus(runStatus);
        if (runStatus == null) {
            logDetail.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
        }
        //上传content到oss，返回路径,设置cloudKey
        String filename = String.format(FILE_PATH_FORMAT, runLogId, typeEnum.getCode(), System.currentTimeMillis());
        String filepath = ossStorageService.uploadJSONFile(filename, content);
        logDetail.setCloudKey(filepath);
        runLogDetailMapper.save(logDetail);
    }

    /** 保存content json数据到oss
     * @param runLogId 执行记录ID
     * @param typeEnum 类型
     * @param relationId 关联ID，前后置动作ID，或者传值检查点ID
     * @param runStatus 执行状态
     * @param content json文件内容
     * */
    @Async("saveLogDetailOss")
    public<T> void saveContentToOss(Long runLogId, LogDetailTypeEnum typeEnum, Long relationId, Integer runStatus,
                                    List<T> content) {
        RunLogDetail logDetail = new RunLogDetail();
        logDetail.setRunLogId(runLogId);
        logDetail.setType(typeEnum.getCode());
        logDetail.setRelationId(relationId);
        logDetail.setRunStatus(runStatus);
        if (runStatus == null) {
            logDetail.setRunStatus(RunStatusEnum.NOT_RUN.getCode());
        }
        //上传content到oss，返回路径,设置cloudKey
        String filename = String.format(FILE_PATH_FORMAT, runLogId, typeEnum.getCode(), System.currentTimeMillis());
        String filepath = ossStorageService.uploadJSONFile(filename, JSON.toJSONString(content));
        logDetail.setCloudKey(filepath);
        runLogDetailMapper.save(logDetail);
    }

    /** 保存runLogDetail，content内容上传到oss
     * */
    @Async("saveLogDetailOss")
    public void saveContentToOss(RunLogDetail logDetail) {
        //上传content到oss，返回路径,设置cloudKey
        String filename = String.format(FILE_PATH_FORMAT, logDetail.getRunLogId(), logDetail.getType(), System.currentTimeMillis());
        String filepath = ossStorageService.uploadJSONFile(filename, logDetail.getContent());
        logDetail.setContent(null);
        logDetail.setCloudKey(filepath);
        runLogDetailMapper.save(logDetail);
    }

    @Async("saveLogDetailOss")
    public<T> void saveContentToOss(RunLogDetail logDetail,List<T> contentList) {
        if(CollectionUtils.isEmpty(contentList)&&logDetail==null){
            return;
        }
        if(CollectionUtils.isEmpty(contentList)){
            logDetail.setContent(null);
            runLogDetailMapper.save(logDetail);
            return;
        }
        //上传content到oss，返回路径,设置cloudKey
        String filename = String.format(FILE_PATH_FORMAT, logDetail.getRunLogId(), logDetail.getType(), System.currentTimeMillis());
        //filepath：log_detail/17216_8_1716295472456.json
        //序列化方式关闭循环引用
        String filepath = ossStorageService.uploadJSONFile(filename, JSON.toJSONString(contentList,SerializerFeature.DisableCircularReferenceDetect));
        logDetail.setContent(null);
        logDetail.setCloudKey(filepath);
        runLogDetailMapper.save(logDetail);
    }

    /** 更新runLogDetail，content内容上传到oss，更新cloudKey文件路径
     * */
    @Async("saveLogDetailOss")
    public void updateContentToOss(RunLogDetail logDetail) {
        //上传content到oss，返回路径,设置cloudKey
        String filename = String.format(FILE_PATH_FORMAT, logDetail.getRunLogId(), logDetail.getType(), System.currentTimeMillis());
        String filepath = ossStorageService.uploadJSONFile(filename, logDetail.getContent());
        logDetail.setCloudKey(filepath);
        logDetail.setContent(null);//清空content
        runLogDetailMapper.updateByPrimaryKey(logDetail);
    }
    @Async("saveLogDetailOss")
    public<T> void updateContentToOss(RunLogDetail logDetail,List<T> contentList) {
        if(CollectionUtils.isEmpty(contentList)&&logDetail==null){
            return;
        }
        if(CollectionUtils.isEmpty(contentList)){
            logDetail.setContent(null);
            runLogDetailMapper.updateByPrimaryKey(logDetail);
            return;
        }
        //上传content到oss，返回路径,设置cloudKey
        String filename = String.format(FILE_PATH_FORMAT, logDetail.getRunLogId(), logDetail.getType(), System.currentTimeMillis());
        String filepath = ossStorageService.uploadJSONFile(filename, JSON.toJSONString(contentList,SerializerFeature.DisableCircularReferenceDetect));
        logDetail.setCloudKey(filepath);
        logDetail.setContent(null);//清空content
        runLogDetailMapper.updateByPrimaryKey(logDetail);
    }

    /** 废弃 */
    @Deprecated
    @Async("saveLogDetailOss")
    public<T> void batchSaveContentToOss(RunLogDetail logDetail,List<T> actionRunLogContentArrayList ) {
        if(Objects.isNull(logDetail)&&CollectionUtils.isEmpty(actionRunLogContentArrayList)){
            return;
        }
        //上传content到oss，返回路径,设置cloudKey
        String key = String.format(FILE_PATH_FORMAT_2, logDetail.getRunLogId(), logDetail.getType(), System.currentTimeMillis());
        ActionRunLogContentDTO contentDTO=new ActionRunLogContentDTO();
        contentDTO.setKey(key);
        String filepath=key+"_"+"ActionRunLogContentDTO";
        //log_detail/17216_8_1716295472456.json
        //17216_8_1716295472456_ActionRunLogContentDTO
        ossRepository.insert(null,contentDTO);
        //logDetail.setContent(null);
        logDetail.setCloudKey(filepath);
        runLogDetailMapper.save(logDetail);
    }

    /**
     * 将web执行结果保存到 runLogDetail表，截图保存到oss
     * @param result
     */
    @Async("saveLogDetailOss")
    public void saveImgToOss(WebCaseRunLogResult result, byte[] fileBytes) {
        if(result==null){
            return;
        }
        RunStatusEnum runStatusEnum = RunStatusEnum.getByName(result.getRunResult());

        if(runStatusEnum!=null){
            // TODO 优化为代码中计算好duration
            CaseRunStep runStep = caseRunStepService.getLastOneByRunLogIdAndType(result.getRunLogId(), RunStepEnum.ENTITY_RUN.getCode());
            //当runStep.getRunDuration有值则代表已经存在数据了
            if(runStep!=null){
                if(RunStatusEnum.START.name().equalsIgnoreCase(runStatusEnum.name())){
                    runStep.setRunStart(System.currentTimeMillis());
                    runStep.setRunStatus(RunStatusEnum.RUNNING.getCode());
                    caseRunStepService.update(runStep);
                    return;
                }
                if(RunStatusEnum.END.name().equalsIgnoreCase(runStatusEnum.name())){
                    runStep.setRunStatus(RunStatusEnum.SUCCESS.getCode());
                    runStep.setRunEnd(System.currentTimeMillis());
                    if(runStep.getRunStart()!=null){
                        runStep.setRunDuration(runStep.getRunEnd()-runStep.getRunStart());
                    }
                    caseRunStepService.update(runStep);
                    return;
                }
                //更新runStep的执行状态
                if(RunStatusEnum.FAILED.name().equalsIgnoreCase(runStatusEnum.name())){
                    runStep.setRunStatus(runStatusEnum.getCode());
                    runStep.setRunEnd(System.currentTimeMillis());
                    if(runStep.getRunStart()!=null){
                        runStep.setRunDuration(runStep.getRunEnd()-runStep.getRunStart());
                    }
                    if (StringUtils.isNotEmpty(result.getRunRemark())) {
                        runStep.setRunResult(result.getRunRemark());
                    }
                    caseRunStepService.update(runStep);
                }

            }

        }
        RunLogDetail logDetail=new RunLogDetail();
        if(fileBytes!=null&&fileBytes.length>0){
            //上传content到oss，返回路径,设置cloudKey
            String filename = String.format(IMG_PATH_FORMAT, result.getRunLogId(),LogDetailTypeEnum.STEP_RUN_RESULT.getCode(), System.currentTimeMillis());
            //方法-1、存到桶里
            String filepath = ossStorageService.uploadBinaryFile(filename, fileBytes);
            logDetail.setCloudKey(filepath);
        }
        logDetail.setRunLogId(result.getRunLogId());
        logDetail.setRelationId(result.getStepId());
        logDetail.setRunStatus(runStatusEnum==null?5:runStatusEnum.getCode());
        logDetail.setContent(result.getRunRemark());
        logDetail.setType(LogDetailTypeEnum.STEP_RUN_RESULT.getCode());
        runLogDetailMapper.save(logDetail);
    }

    /**
     * 将web执行结果保存到 runLogOutputDetail表，文件保存到oss
     * byte[] binaryData = {72, 101, 108, 108, 111}; // 示例二进制数据，对应ASCII "Hello"
     * String text = new String(binaryData, StandardCharsets.UTF_8);
     * System.out.println(text); // 输出: Hello
     * @param result
     */
    @Async("saveLogDetailOss")
    public void saveOutputToOss(WebCaseOutputToResult result, byte[] fileBytes) {

        if(result==null){
            return;
        }
        //文件类型：枚举值：PRINT, FILE
        if(!OutputTypeEnum.getOutputNames().contains(result.getOutputType())){
            return;
        }

        if(result.getStepId()==null || result.getRunLogId()==null){
            return;
        }

        //查询run_log_detail表，获取run_log_detail表Id
//        RunLogDetail lastOneRunLog = this.getLastOneRunLogDetail(result.getRunLogId(), result.getStepId(),
//                LogDetailTypeEnum.STEP_RUN_RESULT.getCode());
//        if(lastOneRunLog==null){
//            return;
//        }
        RunLogOutputDetail outputDetail=new RunLogOutputDetail();
        //outputDetail.setRunLogDetailId(lastOneRunLog.getId());
        outputDetail.setRunLogId(result.getRunLogId());
        outputDetail.setRelationId(result.getStepId());
        outputDetail.setType(OutputTypeEnum.getCode(result.getOutputType()));
        outputDetail.setName(result.getOutputName());

        if(fileBytes!=null&&fileBytes.length>0){
            if(OutputTypeEnum.PRINT.name().equals(result.getOutputType())){
                String text = new String(fileBytes, StandardCharsets.UTF_8);
                outputDetail.setCloudKey(text);
            } else if (OutputTypeEnum.FILE.name().equals(result.getOutputType())) {
                //截取名称末尾文件类型
                String outputName = result.getOutputName();
                String[] split = outputName.split("\\.");
                log.info("文件输出名称,split={}",split);
                if(split.length>1){
                    //上传excel文件到oss，返回路径,设置cloudKey
                    String filename = String.format(FILE_PATH_FORMAT_STEP, result.getRunLogId(), result.getStepId(), System.currentTimeMillis(),split[split.length-1]);
                    String filepath = ossStorageService.uploadBinaryFile(filename, fileBytes);
                    outputDetail.setCloudKey(filepath);
                }
            }
        }
        outputDetailMapper.save(outputDetail);
    }

    public RunLogDetail getLastOneRunLogDetail(Long RunLogId,Long relationId, Integer type){
        Condition<RunLogDetail> condition = new Condition<>(RunLogDetail.class);
        condition.and().andEqual(RunLogDetail::getRunLogId, RunLogId);
        condition.and().andEqual(RunLogDetail::getRelationId, relationId);
        condition.and().andEqual(RunLogDetail::getType, type);
        Hints<RunLogDetail> hints=new Hints<>();
        hints.addSort(RunLogDetail::getId, Direction.DESC);
        List<RunLogDetail> runLogDetailList = runLogDetailMapper.findAllByConditionHints(condition, hints);
        return CollectionUtils.isNotEmpty(runLogDetailList)?runLogDetailList.get(0):null;


    }

    @Test
    public void test(){
        String outputName1 = "星期四.xlsx";
        String[] split1 = outputName1.split("\\.");
        String filename = String.format(FILE_PATH_FORMAT_STEP, "RunLogId", "StepId", System.currentTimeMillis(),split1[split1.length-1]);
        String outputName2 = "星期四";
        String[] split2 = outputName2.split("\\.");

        byte[] binaryData = {72, 101, 108, 108, 111}; // 示例二进制数据，对应ASCII "Hello"
        String text = new String(binaryData, StandardCharsets.UTF_8);
        System.out.println(text); // 输出: Hello

    }

}
