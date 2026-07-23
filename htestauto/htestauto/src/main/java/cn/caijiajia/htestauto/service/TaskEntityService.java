package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.FlowSubCaseSortReq;
import cn.caijiajia.htestauto.common.req.web.QueryTaskEntityReq;
import cn.caijiajia.htestauto.common.req.web.TaskEntityBasicVO;
import cn.caijiajia.htestauto.domain.*;

import cn.caijiajia.htestauto.dto.enums.GeneKeyTypeEnum;
import cn.caijiajia.htestauto.dto.enums.TaskEntitySourceEnum;
import cn.caijiajia.htestauto.dto.enums.TestEntityTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;

import cn.caijiajia.htestauto.mapper.TaskEntityMapper;
import cn.caijiajia.htestauto.mapper.TestEntityMapper;
import cn.caijiajia.htestauto.mapper.TestSectionMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import cn.caijiajia.htestauto.utils.PageUtils;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.*;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/19 14:58
 **/

@Service
public class TaskEntityService {

    @Autowired
    private TaskEntityMapper taskEntityMapper;
    @Autowired
    private TestEntityMapper testEntityMapper;
    @Resource
    private TestEntityService testEntityService;
    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    @Resource
    private TestSectionService sectionService;

    @Resource
    private CaseInfoService caseInfoService;

    public PageInfo<TaskEntityBasicVO> getTaskEntityList(QueryTaskEntityReq query) {

        Condition<TaskEntity> condition = new Condition<>(TaskEntity.class);
        if(query.getType()!=null){
            condition.and().andEqual(TaskEntity::getType, query.getType());
        }
        condition.and().andEqual(TaskEntity::getTaskId, query.getTaskId());
        Hints<TaskEntity> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        List<TaskEntity> taskEntityList  = taskEntityMapper.findAllByConditionHints(condition, hints);
        if(CollectionUtils.isEmpty(taskEntityList)){
            return CommonRespUtils.buildPageResult(Collections.emptyList());
        }
        List<Long> entityIds = taskEntityList.stream().map(TaskEntity::getEntityId).collect(Collectors.toList());

        Condition<TestEntity> condition1 = new Condition<>(TestEntity.class);
        condition1.and().andIn(TestEntity::getId,entityIds);

        if (StringUtils.isNotEmpty(query.getName())) {
            condition1.and().andLike(TestEntity::getName, "%" + query.getName() + "%");
        }

        Hints<TestEntity> hints1 = new Hints<>();
        hints1.addSort("updated_at", Direction.DESC);

        PageUtils.startPage(query.getPageNum(), query.getPageSize());
        List<TestEntity> testEntities = testEntityMapper.findAllByConditionHints(condition1,hints1);
        if(CollectionUtils.isEmpty(testEntities)){
            return CommonRespUtils.buildPageResult(Collections.emptyList());
        }

        Map<Long, List<TaskEntity>> taskEntityMapByEntityId = taskEntityList.stream().collect(Collectors.groupingBy(TaskEntity::getEntityId));

        //分页
        return PageUtils.convertPageResp(testEntities,TaskEntityBasicVO.class,(testEntity, taskEntityBasicVO)->{
            List<TaskEntity> taskEntities = taskEntityMapByEntityId.get(testEntity.getId());
            taskEntityBasicVO.setSource(CollectionUtils.isEmpty(taskEntities)?1:taskEntities.get(0).getSource());
            taskEntityBasicVO.setTaskId(query.getTaskId());
            taskEntityBasicVO.setEntityId(testEntity.getId());
        });

//        List<TaskEntityBasicVO> collect = testEntities.stream().map(testEntity -> {
//            TaskEntityBasicVO taskEntityBasicVO = new TaskEntityBasicVO();
//            BeanUtils.copyProperties(testEntity, taskEntityBasicVO);
//            List<TaskEntity> taskEntities = taskEntityMapByEntityId.get(testEntity.getId());
//            taskEntityBasicVO.setSource(CollectionUtils.isEmpty(taskEntities) ? 1 : taskEntities.get(0).getSource());
//            taskEntityBasicVO.setTaskId(query.getTaskId());
//            return taskEntityBasicVO;
//        }).collect(Collectors.toList());
//
//        PageInfo<TaskEntityBasicVO> pageResp = new PageInfo<>();
//        pageResp.setTotal(testEntities.size());
//        pageResp.setPageSize(query.getPageSize());
//        pageResp.setPageNum(query.getPageNum());
//        pageResp.setList(collect);
//        return pageResp;

    }

    /**
     * 新增模板并关联
     * 绑定任务和模板关系
     * @param testEntityVO
     */
    public Long addTaskEntity(TaskEntityBasicVO testEntityVO){
        //根据来源判断,来源：1-新增, 2-复用 3-复制
        if(testEntityVO.getSource()==1){
            return testEntityService.saveEntity(testEntityVO);
        } else if (testEntityVO.getSource()==2) {
            return this.reUseEntity(testEntityVO);
        } else if (testEntityVO.getSource()==3) {
            return this.copyEntity(testEntityVO);
        }
        return null;
    }
    @Transactional(rollbackFor = Exception.class)
    public Long reUseEntity(TaskEntityBasicVO testEntityVO){
        if(CollectionUtils.isEmpty(testEntityVO.getEntityIds())){
            throw new HTestAutoException("复用的模板ID不能为空！");
        }

        //查出模板基本信息，绑定任务
        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        condition.and().andIn(TestEntity::getId,testEntityVO.getEntityIds());
        List<TestEntity> testEntities = testEntityMapper.findAllByCondition(condition);
        for (TestEntity entity : testEntities) {
            //绑定任务和模板关系
            addTaskEntity(testEntityVO.getTaskId(), entity.getType(),entity.getId(),testEntityVO.getSource());
        }
        return testEntityVO.getTaskId();
    }
    @Transactional(rollbackFor = Exception.class)
    public Long copyEntity(TaskEntityBasicVO testEntityVO){
        if(CollectionUtils.isEmpty(testEntityVO.getEntityIds())){
            new HTestAutoException("复制的模板ID不能为空！");
        }

        //1、查出模板基本信息，并创建
        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        condition.and().andIn(TestEntity::getId,testEntityVO.getEntityIds());
        List<TestEntity> testEntities = testEntityMapper.findAllByCondition(condition);
        for (TestEntity entity : testEntities) {
            TestEntity newEntity = new TestEntity();
            BeanUtils.copyProperties(entity,newEntity);
            newEntity.setId(null);
            //todo 复制模板给一个默认值为"copy_"+entity.getName()，不能控制名称不可重复
            newEntity.setName("copy_"+entity.getName());
            //newEntity.setType(testEntityVO.getType());
            newEntity.setOwner(ParameterThreadLocal.getName());
            newEntity.setOrg(innerSsoCacheService.getOrgByCommonName(ParameterThreadLocal.getName()));
            newEntity.setKey(EncryptUtils.geneKey(newEntity.getName(), GeneKeyTypeEnum.ENTITY.getPrefix()));
            testEntityService.save(newEntity);

            //todo 2、复制片段信息
            //todo 3、复制步骤信息
            List<TestSection> sections = sectionService.getAllSectionByEntityIdStatus(entity.getId(), null);
            sections.forEach(section -> {
                TestSection newSection = new TestSection();
                BeanUtils.copyProperties(section,newSection);
                newSection.setId(null);
                newSection.setEntityId(newEntity.getId());
                //复制片段信息
                sectionService.save(newSection);
                //复制步骤信息
                sectionService.copyTestSectionStep(section.getId(),newSection.getId());
            });
            
            //4、绑定任务和模板关系
            addTaskEntity(testEntityVO.getTaskId(), newEntity.getType(),newEntity.getId(),testEntityVO.getSource());
        }
        return testEntityVO.getTaskId();
    }

    /** 绑定任务和模板关系 */
    public Long addTaskEntity(Long taskId, Integer type,Long entityId, Integer source) {
        //根据任务id和模板id查询
        TaskEntity taskEntitieDO = this.getByTaskIdAndEntityId(taskId, entityId);
        if(taskEntitieDO == null){
            TaskEntity newTaskEntity = new TaskEntity();
            newTaskEntity.setTaskId(taskId);
            newTaskEntity.setType(type);
            newTaskEntity.setEntityId(entityId);
            newTaskEntity.setSource(source);
            newTaskEntity.setCreatedBy(ParameterThreadLocal.getName());
            newTaskEntity.setUpdatedBy(ParameterThreadLocal.getName());
            taskEntityMapper.save(newTaskEntity);
            return newTaskEntity.getId();
        }
        //否则更新，Source（1-新增, 2-复用 3-复制）以第一次绑定为主，一但绑定关系，后续不更新关系类型
        //taskEntitieDO.setSource(source);
        taskEntitieDO.setCreatedBy(ParameterThreadLocal.getName());
        taskEntitieDO.setUpdatedBy(ParameterThreadLocal.getName());
        taskEntityMapper.updateByPrimaryKeySelective(taskEntitieDO);
        return taskEntitieDO.getId();
    }
    public TaskEntity getByTaskIdAndEntityId(Long taskId, Long entityId) {
        List<TaskEntity> taskEntities = taskEntityMapper.getByTaskIdAndEntityId(taskId, entityId);
        if(CollectionUtils.isEmpty(taskEntities)){
            return null;
        }
        return taskEntities.get(0);
    }

    /**
     * 移除模板与任务的关联关系--模板界面删除按钮
     * 模板为新建、复制：直接物理删除模板并移除模板与任务的关联关系，
     *               当模板被用例引用时，抛出不可删除提示
     *               当该模板被其他任务使时（只能是复用），抛出不可删除提示
     * 模板为复用    ：只移除模板与任务的关联关系
     *
     *
     * @param taskId
     * @param entityId
     */
    @Transactional(rollbackFor = Exception.class)
    public void unAttachTaskEntity(Long taskId, Long entityId) {
        if(taskId == null || entityId == null){
            return;
        }

        //根据任务id和模板id查询
        TaskEntity taskEntitieDO = this.getByTaskIdAndEntityId(taskId, entityId);
        if(taskEntitieDO == null){
            return;
        }
        //若模版记录“复用=是”则仅移除当前模板记录（即解除模版与当前任务的关联）；
        //若模板记录“复用=否”则判断当前模板记录是否已被其他任务关联，若是则仅移除当前模板记录（即解除模版与当前任务的关联），若否则在解除关联的同时物理删除本模板数据
        if(!taskEntitieDO.getSource().equals(TaskEntitySourceEnum.REUSE.getCode())){
            //判断当前模板记录是否已被其他任务关联
            Condition<TaskEntity> condition = new Condition<>(TaskEntity.class);
            condition.and().andEqual(TaskEntity::getEntityId, entityId);
            condition.and().andNotEqual(TaskEntity::getTaskId, taskId);
            List<TaskEntity> taskEntities = taskEntityMapper.findAllByCondition(condition);

            if(CollectionUtils.isNotEmpty(taskEntities)){
                //复制、新增的模板被其他任务关联（只能是复用）时，不能删除，要抛出提示
                List<Long> taskIds = taskEntities.stream().map(t -> t.getTaskId()).collect(Collectors.toList());
                throw new HTestAutoException(String.format("当前模板已被任务 %s 关联，不支持删除！",taskIds));
            }

            //todo 删除模板片段、步骤、字段数据
            clearEntityInfo(entityId);
            testEntityService.deleteById(entityId);
        }
        //移除关联关系
        Condition<TaskEntity> condition = new Condition<>(TaskEntity.class);
        condition.and().andEqual(TaskEntity::getTaskId, taskId);
        condition.and().andEqual(TaskEntity::getEntityId, entityId);
        taskEntityMapper.delete(condition);

    }

    /**
     * 清除模板下片段、步骤信息
     * @param entityId
     */

    private void clearEntityInfo(Long entityId) {
        TestEntity entity = testEntityService.getEntityById(entityId);
        if(entity==null){
            return;
        }
        //todo 当前模板是否被用例引用
        List<CaseInfoDO> caseInfoList = caseInfoService.getCaseInfosByEntity(entity.getKey(), entity.getType(),null);
        if(CollectionUtils.isNotEmpty(caseInfoList)){
            List<Long> caseIds = caseInfoList.stream().map(c -> c.getId()).collect(Collectors.toList());
            throw new HTestAutoException(String.format("当前模板已被用例 %s 使用，不支持删除！",caseIds));
        }
        //todo 批量删除模板下片段、步骤、字段值
        sectionService.batchDeleteSectionBaseInfo(entityId);
    }

    /** 根据脚本构建模板 */
    public void buildEntity(){

    }
}

