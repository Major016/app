package cn.caijiajia.htestauto.service;


import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.web.AddTestSectionReq;
import cn.caijiajia.htestauto.common.req.web.EditTestSectionReq;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.GeneKeyTypeEnum;
import cn.caijiajia.htestauto.common.vo.web.SectionStepContentVO;
import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import cn.caijiajia.htestauto.dto.enums.SwitchEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.TestSectionMapper;
import cn.caijiajia.htestauto.mapper.TestSectionStepMapper;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import cn.caijiajia.htestauto.utils.JavaBeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/20 16:46
 **/
@Service
@Slf4j
public class TestSectionService {

    @Autowired
    private TestSectionMapper testSectionMapper;

    @Autowired
    private TestSectionStepMapper testSectionStepMapper;

    @Autowired
    private TestSectionStepService testSectionStepService;

    @Autowired
    private StepFieldService stepFieldService;

    @Autowired
    private CaseDataService caseDataService;

    public TestSection getTestSectionById(Long id) {

        return testSectionMapper.findByPrimaryKey(id);
    }

    public void editTestSection(EditTestSectionReq req) {
        if(req==null){
            return;
        }
        //只有编辑片段名称时，才校验
        if(req.getName()!=null){
            if(req.getId()==null){
                throw new HTestAutoException("片段ID不能为空！");
            }
            TestSection section = getTestSectionById(req.getId());
            if(section==null){
                throw new HTestAutoException("片段不存在！");
            }
            //片段名称长度未控制不超过100字，同一模板下片段名称未控制重复
            checkSectionName(section.getEntityId(),req.getName(),req.getId());
        }

        TestSection testSection = new TestSection();
        testSection.setId(req.getId());
        testSection.setName(req.getName());
        testSection.setStatus(req.getStatus());
        testSection.setDescription(req.getDescription());
        testSection.setUpdatedBy(ParameterThreadLocal.getName());
        testSectionMapper.updateByPrimaryKey(testSection);
    }

    //片段名称长度未控制不超过100字，同一模板下片段名称未控制重复
    private void checkSectionName(Long entityId,String sectionName,Long sectionId) {
        if(entityId==null){
            return;
        }
        if(StringUtils.isBlank(sectionName)){
            throw new HTestAutoException("片段名称不能为空！");
        }
        //长度100
        if (sectionName.length() > 100) {
            throw new HTestAutoException("片段名称长度不能超过100个字符！");
        }
        //同一模板下片段名称不得重复
        Condition<TestSection> condition =new Condition<>(TestSection.class);
        condition.and().andEqual(TestSection::getEntityId, entityId);
        condition.and().andEqual(TestSection::getName, sectionName);
        if(sectionId!=null){
            condition.and().andNotEqual(TestSection::getId,sectionId);
        }
        if(testSectionMapper.findOne(condition)!=null){
            throw new HTestAutoException("同一模板下片段名称不能重复！");
        }
    }

    public List<TestSection> getAllTestSectionByEntityId(Long entityId) {
        Condition<TestSection> condition = new Condition<>(TestSection.class);
        condition.and().andEqual(TestSection::getEntityId, entityId);
        Hints<TestSection> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return testSectionMapper.findAllByConditionHints(condition, hints);
    }

    public List<TestSection> getAllSectionByEntityIdStatus(Long entityId, Integer status) {
        Condition<TestSection> condition = new Condition<>(TestSection.class);
        condition.and().andEqual(TestSection::getEntityId, entityId);
        if(status!=null){
            condition.and().andEqual(TestSection::getStatus, status);
        }
        Hints<TestSection> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return testSectionMapper.findAllByConditionHints(condition, hints);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long addTestSection(AddTestSectionReq testSectionReq) {
        if(testSectionReq == null||testSectionReq.getEntityId()==null){
            return null;
        }
        TestSection newSection = new TestSection();
        newSection.setEntityId(testSectionReq.getEntityId());
        newSection.setCreatedBy(ParameterThreadLocal.getName());
        newSection.setUpdatedBy(ParameterThreadLocal.getName());

        //1、片段添加到尾部
        if(testSectionReq.getPosition()==1){
            //设置sort为MaxSort+1
            Integer maxSort = getMaxSectionSort(testSectionReq.getEntityId());
            newSection.setSort(maxSort+1);
            //根据添加片段的类型，添加片段
            return addTestSectionByType(testSectionReq,newSection);
        }

        //2、在当前选中片段记录前插入一个新的空白片段
        if(testSectionReq.getPosSectionId()==null){
            throw new RuntimeException("插入位置的片段ID不能为空");
        }
        //重新sort排序
        //查询当前模板的所有片段
        List<TestSection> testSections = getAllTestSectionByEntityId(testSectionReq.getEntityId());
        List<Long> testSectionIds = testSections.stream().map(TestSection::getId).collect(Collectors.toList());

        //找到posSectionId的位置
        int index = testSectionIds.indexOf(testSectionReq.getPosSectionId());
        if(index<0){
            throw new RuntimeException("插入位置的片段ID不存在");
        }
        newSection.setSort(testSections.get(index).getSort());
        //List<Long> needSortIds = testSectionIds.subList(index, testSectionIds.size());
        for (int i = index; i <testSections.size(); i++) {
            TestSection testSection = testSections.get(i);
            testSection.setSort(testSection.getSort()+1);
            testSection.setUpdatedBy(ParameterThreadLocal.getName());
            testSectionMapper.updateSort(testSection);
        }
        //根据插入片段的类型，插入片段
        return addTestSectionByType(testSectionReq,newSection);
    }

    public Long addTestSectionByType(AddTestSectionReq testSectionReq, TestSection newSection) {

        //1-空白片段
        if(testSectionReq.getType()==1){
            //片段名称长度未控制不超过100字，同一模板下片段名称未控制重复
            checkSectionName(testSectionReq.getEntityId(),testSectionReq.getName(),null);
            newSection.setName(testSectionReq.getName());
            newSection.setDescription(testSectionReq.getDescription());
            newSection.setKey(EncryptUtils.geneKey(testSectionReq.getName(), GeneKeyTypeEnum.SECTION.getPrefix()));
            testSectionMapper.save(newSection);
            return newSection.getId();
        }else {
            //2-复制片段
            if(testSectionReq.getCopySectionId()==null) {
                throw new RuntimeException("复制片段ID不能为空");
            }
            TestSection copyTestSection = testSectionMapper.findByPrimaryKey(testSectionReq.getCopySectionId());
            newSection.setName("copy_"+copyTestSection.getName());
            //片段名称长度未控制不超过100字，同一模板下片段名称未控制重复
            checkSectionName(testSectionReq.getEntityId(),newSection.getName(),null);
            newSection.setDescription(copyTestSection.getDescription());
            newSection.setKey(EncryptUtils.geneKey(newSection.getName(), GeneKeyTypeEnum.SECTION.getPrefix()));
            testSectionMapper.save(newSection);
            //同时复制所有的步骤
            copyTestSectionStep(copyTestSection.getId(), newSection.getId());
        }
        return newSection.getId();
    }

    public void copyTestSectionStep(Long oldSectionId, Long newSectionId) {

        //查询oldSectionId关联的所有步骤
        List<TestSectionStep> sectionSteps=testSectionStepService.findAllBySectionId(oldSectionId);

        sectionSteps.forEach(sectionStep -> {
            TestSectionStep newSectionStep = new TestSectionStep();
            BeanUtils.copyProperties(sectionStep, newSectionStep);
            newSectionStep.setId(null);
            newSectionStep.setSectionId(newSectionId);
            newSectionStep.setName(sectionStep.getName());
            newSectionStep.setCreatedAt(null);
            newSectionStep.setUpdatedAt(null);
            //保存步骤
            testSectionStepService.save(newSectionStep);
            //todo 保存数据 confField
            stepFieldService.copyStepField(newSectionStep.getId(),sectionStep.getId());
        });

    }


    /** 生成模板片段序号 */
    public Integer getMaxSectionSort(Long entityId) {
        Integer maxSort = testSectionMapper.getMaxSort(entityId);
        maxSort = maxSort == null ? 0 : maxSort;
        return maxSort;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteTestSection(Long id) {

        if(id==null){
            return;
        }
        TestSection testSection = testSectionMapper.findByPrimaryKey(id);
        if(testSection==null){
            return;
        }
        String sectionSwitch = caseDataService.getStepOrSectionSwitch(testSection.getKey());
        log.info("sectionSwitch={}", sectionSwitch);
        if (SwitchEnum.ON.name().equals(sectionSwitch)) {
            throw new HTestAutoException("该片段被用例启用，请先在用例中禁用该片段，再进行删除操作！！");
        }
        //1、删除模板片段下的所有步骤
        List<TestSectionStep> steps = testSectionStepService.findAllBySectionId(id);
        //step、step_field、caseData
        if(CollectionUtils.isEmpty(steps)){
            testSectionMapper.deleteByPrimaryKey(id);
            return;
        }
        steps.stream().forEach(step -> {
            testSectionStepService.delete(step.getId());
        });
        testSectionStepService.deleteBySectionId(id);
        testSectionMapper.deleteByPrimaryKey(id);
    }

    public void sortSection(Long entityId, List<Long> sectionIds) {

        if(CollectionUtils.isEmpty(sectionIds)||entityId==null){
            return;
        }
        //int sort = getMinSort(entityId, sectionIds);
        int sort=1;
        for(Long id: sectionIds){
            TestSection testSection = new TestSection();
            testSection.setId(id);
            testSection.setSort(sort++);
            testSection.setUpdatedBy(ParameterThreadLocal.getName());
            //testSectionMapper.updateSort(testSection);
            testSectionMapper.updateByPrimaryKey(testSection);
        }
    }

    private Integer getMinSort(Long entityId, List<Long> sectionIds) {
        Condition<TestSection> condition = new Condition<>(TestSection.class);
        condition.and().andEqual(TestSection::getEntityId, entityId);
        condition.and().andIn(TestSection::getId, sectionIds);

        Hints<TestSection> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);

        List<TestSection> testSections = testSectionMapper.findAllByConditionHints(condition, hints);
        return testSections.get(0).getSort();
    }

    //获取模板下的所有片段
    public List<TestSectionContentVO> getSectionContent(Long entityId,Integer status) {

        List<TestSection> testSections = getAllSectionByEntityIdStatus(entityId, status);

        if(CollectionUtils.isEmpty(testSections)){
            return Collections.emptyList();
        }
        List<TestSectionContentVO> testSectionContentVOS =
                JavaBeanUtils.copyBeans(testSections, TestSectionContentVO.class, testSectionContentVO -> {
                    //填充每个片段下的所有步骤
                    //List<TestSectionStep> testSectionSteps = testSectionStepService.findAllBySectionId(testSectionContentVO.getId());
                    List<SectionStepContentVO> sectionStepContentVOS = testSectionStepService.getAllStepContentOnSectionId(testSectionContentVO.getId(),status);
                    testSectionContentVO.setChildren(sectionStepContentVOS);
                });

        return testSectionContentVOS;
    }
    public Long save(TestSection testSection) {
        //todo 片段KEY（系统生成SEC_xxxxx）
        testSection.setKey(EncryptUtils.geneKey(testSection.getName(), GeneKeyTypeEnum.SECTION.getPrefix()));
        testSection.setCreatedBy(ParameterThreadLocal.getName());
        testSection.setUpdatedBy(ParameterThreadLocal.getName());
        testSectionMapper.save(testSection);
        return testSection.getId();
    }

    /**
     * 删除片段基本信息
     */
    public void batchDeleteSectionBaseInfo(Long entityId){

        //todo 删除模板数据、片段、步骤、断言
        List<TestSection> sections = this.getAllSectionByEntityIdStatus(entityId, null);
        if(CollectionUtils.isEmpty(sections)){
            return;
        }
        sections.forEach(section->{
            //1、批量删除该片段下所有步骤
            testSectionStepService.batchDeleteStepBaseInfo(section.getId());
            //2、删除片段
            testSectionMapper.deleteByPrimaryKey(section.getId());
        });


    }
}
