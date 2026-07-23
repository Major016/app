package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestauto.common.vo.CaseDetailVO;
import cn.caijiajia.htestauto.dto.enums.EntityTypeEnum;
import cn.caijiajia.htestauto.dto.enums.TestEntityTypeEnum;
import cn.caijiajia.htestengine.domain.CaseInfoDO;
import cn.caijiajia.htestengine.domain.ConfDatasource;
import cn.caijiajia.htestengine.domain.EntryInfo;
import cn.caijiajia.htestengine.domain.TestEntity;
import cn.caijiajia.htestengine.mapper.CaseInfoMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Service
public class CaseInfoService {

    @Resource
    private CaseInfoMapper caseInfoMapper;

    @Resource
    private ConfDatasourceService confDatasourceService;

    @Resource
    private EntryInfoService entryInfoService;

    @Resource
    private TestEntityService testEntityService;

    public CaseInfoDO getById(Long id) {
        return caseInfoMapper.getById(id);
    }

    public CaseDetailVO getCaseDetail(Long id) {
        CaseDetailVO result = new CaseDetailVO();
        CaseInfoDO caseInfoDO = this.getById(id);
        BeanUtils.copyProperties(caseInfoDO, result);
        result.setId(caseInfoDO.getId());
        if (StringUtils.isNotEmpty(caseInfoDO.getEnv())) {
            result.setEnvList(Arrays.asList(caseInfoDO.getEnv().split(",")));
        }
        //获取测试对象，获取请求入口
        result.setEntityName(this.getCaseEntityName(caseInfoDO));
        //获取请求入口信息
        if (caseInfoDO.getEntryId() != null) {
            EntryInfo entryInfo = entryInfoService.getById(caseInfoDO.getEntryId());
            result.setEntryName(entryInfo.getName());
        }
        return result;
    }

    public String getCaseEntityName(CaseInfoDO caseInfoDO) {
        if (EntityTypeEnum.API.getCode().equals(caseInfoDO.getEntityType())) {
            TestEntity testEntity = testEntityService.getBaseColumn(TestEntityTypeEnum.API, caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion());
            if(testEntity == null){
                return null;
            }
            return testEntity.getPath() + "-" + testEntity.getName();
        } else {
            TestEntity testEntity = testEntityService.getBaseColumn(caseInfoDO.getEntityType(), caseInfoDO.getEntityId(), caseInfoDO.getEntityVersion());
            if(testEntity==null){
                return null;
            }
            return testEntity.getName();
        }
    }
}
