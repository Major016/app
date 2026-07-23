package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestauto.common.vo.CaseDetailVO;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.dto.*;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestengine.domain.*;
import cn.caijiajia.htestengine.dto.PreHandleResultDTO;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/4/16
 */
@Service
@Slf4j
public class PreHandleService {

    @Resource
    private RunLogDetailService runLogDetailService;

    @Resource
    private CaseInfoService caseInfoService;

    @Resource
    private CaseDataAssertService caseDataAssertService;

    @Resource
    private EntryInfoService entryInfoService;

    @Resource
    private TestEntityService testEntityService;

    @Resource
    private HTestAutoService hTestAutoService;

    /** 执行用例前的准备动作，保存基本信息到run_log_detail中，runStatus=1
     * 接口基本信息、接口定义请求参数、请求定义应答参数。由于都来源于ApiDocInfo，保存为一条
     * 请求入口信息
     * 用例基本信息
     * 前后置动作
     * 传值和检查点
     * */
    public PreHandleResultDTO preHandle(TriggerRunDTO runDTO) {
        PreHandleResultDTO result = new PreHandleResultDTO();

        //1.保存用例基本信息
        CaseDetailVO caseInfoDO = caseInfoService.getCaseDetail(runDTO.getCaseId());
        log.info("初始化,保存用例基本信息,caseId={},runLogId={}", runDTO.getCaseId(), runDTO.getRunLogId());
        runLogDetailService.saveContentToOss(runDTO.getRunLogId(), LogDetailTypeEnum.CASE_INFO, null, null, Arrays.asList(caseInfoDO));

        //2.保存接口信息，直接从test_entity中查询apiContent字段
        if (EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
            ApiDefinition apiDefinition = testEntityService.convertToApiDefinition(caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion());
            result.setApiDefinition(apiDefinition);
            log.info("初始化,保存接口信息,caseId={},runLogId={}", runDTO.getCaseId(), runDTO.getRunLogId());
            runLogDetailService.saveContentToOss(runDTO.getRunLogId(), LogDetailTypeEnum.API_INFO, null, null, Arrays.asList(apiDefinition));
        } else {
            TestEntity testEntity = testEntityService.getByKeyAndVersion(caseInfoDO.getEntityType(), caseInfoDO.getEntityId(), null);
            result.setTestEntity(testEntity);
            log.info("初始化保存WEB模板信息-基本信息, caseId={}, runLogId={}", runDTO.getCaseId(), runDTO.getRunLogId());
            runLogDetailService.saveContentToOss(runDTO.getRunLogId(), LogDetailTypeEnum.TMPL_BASIC_INFO, null, null, ImmutableList.of(testEntity));
            // 保存模版信息-模版内容
            TestEntityContentVO entityContentVO = hTestAutoService.getEntityContent(testEntity.getId());
            log.info("初始化保存WEB模板信息-模版内容, caseId={}, runLogId={}", runDTO.getCaseId(), runDTO.getRunLogId());
            runLogDetailService.saveContentToOss(runDTO.getRunLogId(), LogDetailTypeEnum.TMPL_CONTENT_INFO, testEntity.getId(), null, ImmutableList.of(entityContentVO));
        }
        //3.保存请求入口信息，包括其中的参数
        EntryInfoWithParamDTO entryInfoWithParamDTO = new EntryInfoWithParamDTO();
        if (EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
            EntryInfo entryInfo = entryInfoService.getById(caseInfoDO.getEntryId());
            BeanUtils.copyProperties(entryInfo, entryInfoWithParamDTO);
            List<EntryParamVO> entryParamVOList = entryInfoService.getEntryAllParam(caseInfoDO.getEntryId(), runDTO.getEnv());
            entryInfoWithParamDTO.setParams(entryParamVOList);
            log.info("初始化,保存请求入口信息,caseId={},runLogId={}", runDTO.getCaseId(), runDTO.getRunLogId());
            runLogDetailService.saveContentToOss(runDTO.getRunLogId(), LogDetailTypeEnum.ENTRY_INFO, entryInfo.getId(), null, Arrays.asList(entryInfoWithParamDTO));
        }
        //保存传值和检查点。content格式：CaseDataAssert
//        if (EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
//            List<CaseDataAssert> passAndAssertList = caseDataAssertService.getByCaseId(runDTO.getCaseId(), runDTO.getEnv(), null);
//            result.setPassAndAssertList(passAndAssertList);
//        }

        List<CaseDataAssert> passAndAssertList = caseDataAssertService.getByCaseId(runDTO.getCaseId(), runDTO.getEnv(), null);

        //排除传值步骤参数类型传值
        List<CaseDataAssert> assertExcludeStepPass = passAndAssertList.stream()
                .filter(item -> !item.getFromType().equals(PassValueFromTypeEnum.PASS_STEP_PARAM.getCode()))
                .collect(Collectors.toList());

        result.setPassAndAssertList(assertExcludeStepPass);

        result.setCaseEntityType(caseInfoDO.getEntityType());
        result.setEntryId(caseInfoDO.getEntryId());
        return result;
    }

}
