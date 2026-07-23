package cn.caijiajia.htestauto.service;

import cn.caijiajia.apicenter.common.dto.ApiDocInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.web.*;
import cn.caijiajia.htestauto.configuration.Configs;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.EntityTypeEnum;
import cn.caijiajia.htestauto.dto.enums.GeneKeyTypeEnum;
import cn.caijiajia.htestauto.common.vo.web.TestEntityContentVO;
import cn.caijiajia.htestauto.dto.api.ApiInfo;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.contant.CommonConstant;
import cn.caijiajia.htestauto.dto.enums.EntityStatusEnum;
import cn.caijiajia.htestauto.dto.enums.TestEntityTypeEnum;
import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.TestEntityMapper;
import cn.caijiajia.htestauto.utils.ApiCenterUtils;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import cn.caijiajia.htestauto.utils.HTestAutoUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/4/30
 */
@Service
@Slf4j
public class TestEntityService {

    @Resource
    private TestEntityMapper testEntityMapper;

    @Resource
    private ApiCenterService apiCenterService;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;
    @Resource
    private TaskEntityService taskEntityService;

    @Resource
    private TestSectionService testSectionService;
    @Resource
    private TestSectionStepService sectionStepService;
    @Resource
    private Configs configs;

    @Resource
    private CaseInfoService caseInfoService;

    /** 从apicenter获取接口信息，计算参数key，保存 */
    public ApiDefinition saveFromApiCenter(Integer entityType,String apiId, String apiVersion) {
        if(StringUtils.isEmpty(apiId) || StringUtils.isEmpty(apiVersion)){
            return null;
        }
        if(EntityTypeEnum.getWebTypeCode().contains(entityType)){
            //编辑web用例时，或者添加子用例时，web模板不需要保存和初始化
            return null;
        }

        //此处，不论接口是否存在，都去apicenter查询。不存在则新增，存在则更新。后续对接apicenter接口变更通知后再使用
//        if (this.apiExist(TestEntityTypeEnum.API, apiId, apiVersion)) {
//            //查询apiInfo
//            TestEntity testEntity = getTestEntityByKey(TestEntityTypeEnum.API, apiId, apiVersion);
//            return JSON.parseObject(testEntity.getApiContent(), ApiDefinition.class);
//        }
        TestEntity oldEntity = getTestEntityByKey(TestEntityTypeEnum.API, apiId, apiVersion);
        //1.apicenter获取接口信息
        ApiDocInfo apiDocInfo=null;
        if(configs.getApiDefinitionSwitch()==1){
            apiDocInfo = apiCenterService.getApiWithDiff(apiId, null, apiVersion, false);
        }else {
            apiDocInfo = apiCenterService.getApiDetail(apiId, apiVersion);
        }
        ApiInfo apiInfo = JSON.parseObject(JSON.toJSONString(apiDocInfo), ApiInfo.class);
        //2.apicenter原始结构，不再计算参数key
//        ApiCenterUtils.geneKey(apiInfo);
        //3.保存
        TestEntity testEntity = new TestEntity();
        testEntity.setType(TestEntityTypeEnum.API.getCode());
        testEntity.setAppName(apiInfo.getContext());
        testEntity.setKey(apiId);
        testEntity.setVersion(apiVersion);
        testEntity.setName(apiInfo.getApiName());
        testEntity.setMethod(apiInfo.getMethod());
        testEntity.setPath(apiInfo.getUrl());
        testEntity.setStatus(apiInfo.getApiStatus().getStatusName());
        testEntity.setContent(JSON.toJSONString(apiInfo));
        testEntity.setOwner(ParameterThreadLocal.getName());
        testEntity.setDescription(apiInfo.getApiNote());
        testEntity.setOrg(innerSsoCacheService.getOrgByCommonName(ParameterThreadLocal.getName()));

        //apiInfo转化为自定义格式，并计算参数key，保存为apiContent
        ApiDefinition apiDefinition = ApiCenterUtils.convert(apiInfo);
       /* //获取配置
        ApiDefinition apiDefinition=null;
        if(configs.getApiDefinitionSwitch()==1){
            apiDefinition = ApiCenterUtils.convert(apiInfo,1);
        }else {
            apiDefinition = ApiCenterUtils.convert(apiInfo);
        }*/

        testEntity.setApiContent(JSON.toJSONString(apiDefinition));

        //不存在，则新增
        if (oldEntity == null) {
            this.save(testEntity);
            return apiDefinition;
        }
        //存在则更新
        testEntity.setId(oldEntity.getId());
        testEntityMapper.updateByPrimaryKey(testEntity);
        return apiDefinition;
    }

    /** 根据类型和key查询
     * @param typeEnum 类型
     * @param key apiId或者模板ID
     * @param version api版本
     * */
    public TestEntity getByKeyAndVersion(TestEntityTypeEnum typeEnum, String key, String version) {
        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        condition.and().andEqual(TestEntity::getType, typeEnum.getCode());
        condition.and().andEqual(TestEntity::getKey, key);
        if (StringUtils.isNotEmpty(version)) {
            condition.and().andEqual(TestEntity::getVersion, version);
        }
        return testEntityMapper.findOne(condition);
    }

    public ApiInfo transferEntity2ApiInfo(String key, String version) {
        TestEntity testEntity = getByKeyAndVersion(TestEntityTypeEnum.API, key, version);
        if (Objects.isNull(testEntity)){
            return new ApiInfo();
        }
        return JSON.parseObject(testEntity.getContent(), ApiInfo.class);
    }

    public ApiDefinition convertToApiDefinition(String key, String version) {
        TestEntity testEntity = getByKeyAndVersion(TestEntityTypeEnum.API, key, version);
        return testEntity == null ? new ApiDefinition() : JSON.parseObject(testEntity.getApiContent(), ApiDefinition.class);
    }

    public Long save(TestEntity entity) {
        entity.setCreatedBy(ParameterThreadLocal.getName());
        entity.setUpdatedBy(ParameterThreadLocal.getName());
        testEntityMapper.save(entity);
        return entity.getId();
    }

    public void update(TestEntity entity) {
        entity.setUpdatedBy(ParameterThreadLocal.getName());
        testEntityMapper.updateByPrimaryKey(entity);
    }

    /** 只查询基本字段
     * @param typeEnum 类型
     * @param key apiId
     * @param version apiVersion
     * */
    public TestEntity getBaseColumn(TestEntityTypeEnum typeEnum, String key, String version) {
        return testEntityMapper.queryBaseInfo(typeEnum.getCode(), key, version);
    }

    public TestEntity getBaseColumn(Integer type, String key, String version) {
        return testEntityMapper.queryBaseInfo(type, key, version);
    }

    /** 指定api版本是否存在
     * @param typeEnum 类型
     * @param key apiId
     * @param version apiVersion
     * */
    public boolean apiExist(TestEntityTypeEnum typeEnum, String key, String version) {
        return testEntityMapper.getCount(typeEnum.getCode(), key, version) > 0;
    }

    /** 指定api版本是否存在
     * @param typeEnum 类型
     * @param key apiId
     * @param version apiVersion
     * */
    public TestEntity getTestEntityByKey(TestEntityTypeEnum typeEnum, String key, String version) {
        //return testEntityMapper.getTestEntityByKey(typeEnum.getCode(), key, version);
        List<TestEntity> testEntities = testEntityMapper.getTestEntityByKey(typeEnum.getCode(), key, version);
        if(CollectionUtils.isEmpty(testEntities)){
            return null;
        }
        return testEntities.get(0);
    }

    public TestEntity getTestEntityByKey(String key, Integer type,String version){
        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        condition.and().andEqual(TestEntity::getKey,key);
        if(type!=null){
            condition.and().andEqual(TestEntity::getType,type);
        }
        if(StringUtils.isNotEmpty(version)){
            condition.and().andEqual(TestEntity::getVersion,version);
        }

        List<TestEntity> testEntities = testEntityMapper.findAllByCondition(condition);
        if(CollectionUtils.isEmpty(testEntities)){
            return null;
        }
        return testEntities.get(0);
    }



    @Transactional(rollbackFor = Exception.class)
    public Long saveEntity(TaskEntityBasicVO testEntityVO){
        if(testEntityVO==null){
            return null;
        }
        //WEB模板名称不得相同、模板初始版本号V1.0
        //模板名称字段长度未控制100字，模板名称未控制重复
        checkEntityName(null,testEntityVO.getName(),testEntityVO.getType());

        //1、新增模板
        TestEntity testEntity = new TestEntity();
        BeanUtils.copyProperties(testEntityVO,testEntity);
        testEntity.setStatus(EntityStatusEnum.NEW.getDesc());
        testEntity.setVersion("V1.0");
        testEntity.setOwner(ParameterThreadLocal.getName());
        testEntity.setOrg(innerSsoCacheService.getOrgByCommonName(ParameterThreadLocal.getName()));
        testEntity.setKey(EncryptUtils.geneKey(testEntity.getName(), GeneKeyTypeEnum.ENTITY.getPrefix()));
        this.save(testEntity);
        //3、把模板关联任务
        if(testEntityVO.getTaskId()!=null){
            taskEntityService.addTaskEntity(testEntityVO.getTaskId(),testEntityVO.getType(),testEntity.getId(),testEntityVO.getSource());
        }
        return testEntity.getId();
    }

    //生成Entity-key 并更新Entity
    public void updateEntityKey(TestEntity testEntity){
        testEntity.setUpdatedAt(LocalDateTime.now());
        String keyFormat = String.format(CommonConstant.GENE_KEY_FORMAT,GeneKeyTypeEnum.ENTITY.getPrefix(), HTestAutoUtils.getUUIDPrefix(), testEntity.getName(),System.currentTimeMillis());
        String key = EncryptUtils.geneMd5(keyFormat);
        testEntity.setKey(key);
        testEntityMapper.updateByPrimaryKey(testEntity);
    }

    public void checkEntityName(Long id,String name,Integer type) {

        if(StringUtils.isBlank(name)){
            throw new HTestAutoException("WEB模板名称不能为空！");
        }
        //长度100
        if (name.length() > 100) {
            throw new HTestAutoException("WEB模板名称长度不能超过100个字符！");
        }
        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        condition.and().andEqual(TestEntity::getName, name);
        if(type!=null){
            condition.and().andEqual(TestEntity::getType,type);
        }
        if(id != null){
            condition.and().andNotEqual(TestEntity::getId,id);
        }
        if (testEntityMapper.findOne(condition) != null) {
            throw new HTestAutoException("WEB模板名称已经存在！");
        }
    }
    /** 删除模板 */
    public void deleteById(Long id) {
        testEntityMapper.deleteByPrimaryKey(id);
    }

    /** 修改模板 */

    @Transactional(rollbackFor = Exception.class)
    public void updateEntityVO(EntityVO entityVO) {

        //测试一下这个方法updateByPrimaryKey，不为null的属性才会更新吗
        if(entityVO==null){
            return;
        }
        TestEntity originEntity = testEntityMapper.findByPrimaryKey(entityVO.getId());

        if(StringUtils.isNotEmpty(entityVO.getName())){
            checkEntityName(entityVO.getId(),entityVO.getName(),originEntity.getType());
        }

        TestEntity testEntityEdit = new TestEntity();
        BeanUtils.copyProperties(entityVO,testEntityEdit);
        testEntityEdit.setId(entityVO.getId());
        //负责人有修改，同步修改负责组
        if (StringUtils.isNotEmpty(entityVO.getOwner()) && !StringUtils.equals(entityVO.getOwner(), originEntity.getOwner())) {
            testEntityEdit.setOrg(innerSsoCacheService.getOrgByCommonName(entityVO.getOwner()));
        }
        //修改了模板所属应用，同步更新用例中测试对象
        if(StringUtils.isNotEmpty(entityVO.getAppName()) && !StringUtils.equals(entityVO.getAppName(),originEntity.getAppName())){
            List<CaseInfoDO> caseInfoS = caseInfoService.getCaseInfosByEntity(originEntity.getKey(), originEntity.getType(), null);
            if(CollectionUtils.isNotEmpty(caseInfoS)){
                caseInfoS.forEach(caseInfo->{
                    caseInfo.setEntityApp(entityVO.getAppName());
                    caseInfoService.update(caseInfo);
                });
            }
        }
        testEntityEdit.setUpdatedBy(ParameterThreadLocal.getName());
        testEntityMapper.updateByPrimaryKey(testEntityEdit);
    }

    public List<TestEntity> getEntityList(QueryTestEntityReq req) {

        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        if (req.getId() != null) {
            condition.and().andEqual(TestEntity::getId, req.getId());
        }
        if (req.getType() != null) {
            condition.and().andNotEqual(TestEntity::getType, TestEntityTypeEnum.API.getCode());
        }
        if(StringUtils.isNotEmpty(req.getName())){
            condition.and().andLike(TestEntity::getName, "%" + req.getName()+"%");
        }
        if(StringUtils.isNotEmpty(req.getOwner())){
            condition.and().andLike(TestEntity::getOwner, req.getOwner());
        }
        if (StringUtils.isNotEmpty(req.getAppName())) {
            condition.and().andEqual(TestEntity::getAppName, req.getAppName());
        }
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(TestEntity::getType, req.getTypeList());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(TestEntity::getStatus, req.getStatusList());
        }
        if (CollectionUtils.isNotEmpty(req.getExecEngineList())) {
            condition.and().andIn(TestEntity::getExecEngine, req.getExecEngineList());
        }
        if (StringUtils.isNotEmpty(req.getOrg())) {
            condition.and().andEqual(TestEntity::getOrg, req.getOrg());
        }
        if (CollectionUtils.isNotEmpty(req.getStartTime())) {
            condition.and().andBetween(TestEntity::getCreatedAt, req.getStartTime().get(0), req.getStartTime().get(1));
        }
        Hints<TestEntity> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        return testEntityMapper.findAllByConditionHints(condition, hints);
    }

    public TestEntity getEntityById(Long id) {
        return testEntityMapper.findByPrimaryKey(id);
    }

    public List<TestEntity> getAllTestEntity() {
        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        //condition.and().andEqual(TestEntity::getType, TestEntityTypeEnum.WEB.getCode());
        condition.and().andIn(TestEntity::getType, TestEntityTypeEnum.getEntityTypeCodeSet());
        //todo 模板状态需要过滤吗
        return testEntityMapper.findAllByCondition(condition);
    }

    public TestEntityContentVO getEntityContent(Long id) {
        TestEntity testEntity = testEntityMapper.findByPrimaryKey(id);
        if(testEntity==null){
            return null;
        }
        return this.getEntityContent(id, null);
    }

    public TestEntityContentVO getEntityContentFilterStatus(String key) {

        //TestEntity testEntity = getTestEntityByKey(TestEntityTypeEnum.WEB, key, null);
        TestEntity testEntity = getTestEntityByKey( key, null,null);
        if(testEntity==null){
            return null;
        }
        return this.getEntityContent(testEntity.getId(),1);
    }
    public TestEntityContentVO getEntityContent(Long id,Integer status) {

        TestEntityContentVO entityContentVO = new TestEntityContentVO();
        //BeanUtils.copyProperties(testEntity,entityContentVO);
        entityContentVO.setId(id);
        //查询模板下的所有片段，携带步骤内容
        List<TestSectionContentVO> sectionContents = testSectionService.getSectionContent(id,status);
        entityContentVO.setTestSectionVOList(sectionContents);

        return entityContentVO;
    }

    /**
     * 模板元素移动后排序
     * @param req
     * 模板下的片段数量不会少，只会序列发生变化
     * 片段下的步骤序列、数量都可能发生变化
     *
     * 所有的都做更新操作
     */
    public void sortSection(SectionSortReq req) {

        //todo 控制片段和步骤不可跨类型移动

        if(req==null){
            return;
        }
        Long entityId = req.getEntityId();
        List<SectionSortDetail> sectionSortDetails = req.getSections();
        if(CollectionUtils.isEmpty(sectionSortDetails)){
            return;
        }

        List<Long> nowSectionIds = sectionSortDetails.stream().map(SectionSortDetail::getSectionId).collect(Collectors.toList());

        //步骤不会少,只会顺序变化
        testSectionService.sortSection(entityId, nowSectionIds);

        for (SectionSortDetail detail:sectionSortDetails) {
            //片段下的新的步骤序列
            List<Long> nowStepIds = detail.getStepIds();
            //更新片段下的所有步骤
            sectionStepService.sortStep(detail.getSectionId(), nowStepIds);
        }
    }






    /**
     * 待废弃
     * @param req
     */
    public void sortSectionOld(SectionSortReq req) {

        if(req==null){
            return;
        }
        Long entityId = req.getEntityId();
        //1、模板下的片段序列处理
        List<SectionSortDetail> sectionSortDetails = req.getSections();
        if(CollectionUtils.isEmpty(sectionSortDetails)){
            return;
        }
        List<Long> nowSectionIds = sectionSortDetails.stream().map(SectionSortDetail::getSectionId).collect(Collectors.toList());
        //获取模板下的所有片段
        List<TestSection> oldTestSections = testSectionService.getAllTestSectionByEntityId(entityId);
        List<Long> oldSectionIds = oldTestSections.stream().map(TestSection::getId).collect(Collectors.toList());
        //步骤数量不会变化，变化了就是异常了
        if(CollectionUtils.isEmpty(nowSectionIds)||CollectionUtils.isEmpty(oldSectionIds)){
            return;
        }
        //当模板下序列的步骤不同时，才做调整
        if(!CollectionUtils.isEqualCollection(nowSectionIds, oldSectionIds)){
            //步骤不会少只会顺序变化
            testSectionService.sortSection(entityId, nowSectionIds);
        }

        //2、片段下的序列处理
        for (SectionSortDetail detail:sectionSortDetails) {
            //片段下的步骤序列
            List<Long> nowStepIds = detail.getStepIds();
            //获取片段下的所有步骤
            List<TestSectionStep> oldTestSectionSteps = sectionStepService.findAllBySectionId(detail.getSectionId());
            List<Long> oldStepIds =null;
            if(CollectionUtils.isNotEmpty(oldTestSectionSteps)){
                oldStepIds = oldTestSectionSteps.stream().map(TestSectionStep::getId).collect(Collectors.toList());
            }

            //步骤id没变化，不做调整
            if(CollectionUtils.isEqualCollection(nowStepIds, oldStepIds)){
                continue;
            }
            //步骤id变化，才做调整
            //现在步骤为空，说明该片段下现在没有步骤，做删除操作
            if(CollectionUtils.isEmpty(nowStepIds)&&CollectionUtils.isNotEmpty(oldStepIds)){
                //删除该片段下所有步骤，不能删，因为移动后其他会做处理
//                sectionStepService.deleteBySectionId(detail.getSectionId());
                continue;
            }

            //原来步骤为空，说明该片段下新增入步骤，做新增操作
            if(CollectionUtils.isEmpty(oldSectionIds)&&CollectionUtils.isNotEmpty(nowSectionIds)){
                //新增,修改原步骤的SectionId即可
                sectionStepService.updateSectionIdByIds(nowSectionIds,detail.getSectionId());
                continue;
            }
            //可能步骤数量变化、顺序变化

            //2.1、当数量一致时，仅顺序变化：片段内移动
            if(nowStepIds.size()==oldStepIds.size()){
                sectionStepService.sortStep(detail.getSectionId(), nowStepIds);
            } else{
                //2.2 数量、顺序都变化：从一个片段移动到另一个片段

                //方案一：删除原片段下所有步骤，然后新增新的片段 这样则上面的修改步骤Id的改为新增，不然会存在下一个修改，但上一个删，删了则步骤对应的数据也会删

                //方案二：对比新旧steps，找出新增、删除、移动的步骤，做对应调整
                for (Long stepId:nowStepIds){

                }

            }

        }

    }
}
