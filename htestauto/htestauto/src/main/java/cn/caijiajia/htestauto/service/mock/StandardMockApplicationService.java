package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockAppReq;
import cn.caijiajia.htestauto.domain.StandardMockApplication;
import cn.caijiajia.htestauto.domain.StandardMockInterface;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import cn.caijiajia.htestauto.dto.enums.IsDelEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.StandardMockApplicationMapper;
import cn.caijiajia.htestauto.mapper.StandardMockInterfaceMapper;
import cn.caijiajia.htestauto.mapper.StandardMockSceneMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class StandardMockApplicationService {

    @Resource
    private StandardMockApplicationMapper standardMockApplicationMapper;

    @Resource
    private StandardMockInterfaceMapper standardMockInterfaceMapper;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    public PageInfo<StandardMockApplication> queryList(QueryStandardMockAppReq req) {
        if(StringUtils.isEmpty(req.getEnv())) {
            throw new HTestAutoException("环境不能为空！");
        }
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Condition<StandardMockApplication> condition = new Condition<>(StandardMockApplication.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(StandardMockApplication::getName, "%" + req.getName() + "%");
        }
        if (CollectionUtils.isNotEmpty(req.getAppNameList())) {
            condition.and().andIn(StandardMockApplication::getAppName, req.getAppNameList());
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            condition.and().andEqual(StandardMockApplication::getUpdatedBy, req.getUpdatedBy());
        }
        if (StringUtils.isNotEmpty(req.getEnv())) {
            condition.and().andEqual(StandardMockApplication::getEnv, req.getEnv());
        }
        if (Objects.nonNull(req.getSwitchFlag())) {
            condition.and().andIn(StandardMockApplication::getSwitchFlag, req.getSwitchFlag());
        }
        if (Objects.nonNull(req.getSource())) {
            condition.and().andIn(StandardMockApplication::getSource, req.getSource());
        }
        // 未删除的
        condition.and().andEqual(StandardMockApplication::getIsDel, IsDelEnum.UN_DEL.getCode());
        Hints<StandardMockApplication> hints = new Hints<>();
        hints.addSort(req.getSortBy(), Direction.valueOf(req.getDirect()));
        return CommonRespUtils.buildPageResult(standardMockApplicationMapper.findAllByConditionHints(condition, hints));
    }

    public Long addStandardMockApplication(StandardMockApplication addReq) {
        if (StringUtils.isEmpty(addReq.getEnv())) {
            throw new HTestAutoException("环境不能为空！");
        }

        StandardMockApplication findStandardMockApplication = findOneStandardMockApplicationByCondition(addReq.getAppName(), addReq.getEnv(), IsDelEnum.UN_DEL.getCode());
        if (Objects.nonNull(findStandardMockApplication)) {
            throw new HTestAutoException("该应用Mock已存在！");
        }
        StandardMockApplication standardMockApplication = new StandardMockApplication();
        BeanUtils.copyProperties(addReq, standardMockApplication);
        standardMockApplication.setCreatedBy(ParameterThreadLocal.getName());
        standardMockApplication.setUpdatedBy(ParameterThreadLocal.getName());
        standardMockApplicationMapper.save(standardMockApplication);
        return standardMockApplication.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public Long updateStandardMockApplication(StandardMockApplication updateReq) {
        if (StringUtils.isEmpty(updateReq.getEnv())) {
            throw new HTestAutoException("环境不能为空！");
        }
        if (Objects.isNull(updateReq.getId())) {
            throw new HTestAutoException("id不能为空！");
        }
        StandardMockApplication findStandardMockApplication = standardMockApplicationMapper.findByPrimaryKey(updateReq.getId());

        if (Objects.isNull(findStandardMockApplication)) {
            throw new HTestAutoException("该Mock应用不存在！");
        }

        BeanUtils.copyProperties(updateReq, findStandardMockApplication);
        // 禁止修改env
        findStandardMockApplication.setEnv(null);
        findStandardMockApplication.setUpdatedBy(ParameterThreadLocal.getName());
        findStandardMockApplication.setUpdatedAt(null);
        standardMockApplicationMapper.updateByPrimaryKey(findStandardMockApplication);
        // 判断isDel
        if (Objects.equals(IsDelEnum.IS_DEL.getCode(), updateReq.getIsDel())) {
            // 删除关联的接口和场景
            deleteRelatedInterfacesAndScenes(findStandardMockApplication.getId());
        }
        return findStandardMockApplication.getId();
    }

    /**
     * 删除应用关联的接口和场景
     * @param applicationId 应用ID
     */
    private void deleteRelatedInterfacesAndScenes(Long applicationId) {
        // 查询未删除的接口
        Condition<StandardMockInterface> interfaceCondition = new Condition<>(StandardMockInterface.class);
        interfaceCondition.and().andEqual(StandardMockInterface::getApplicationId, applicationId);
        interfaceCondition.and().andEqual(StandardMockInterface::getIsDel, IsDelEnum.UN_DEL.getCode());
        List<StandardMockInterface> interfaces = standardMockInterfaceMapper.findAllByCondition(interfaceCondition);

        if (CollectionUtils.isEmpty(interfaces)) {
            return;
        }

        // 删除接口及其关联的场景
        for (StandardMockInterface mockInterface : interfaces) {
            deleteInterfaceAndRelatedScenes(mockInterface);
        }
    }

    /**
     * 删除接口及其关联的场景
     * @param mockInterface 接口信息
     */
    private void deleteInterfaceAndRelatedScenes(StandardMockInterface mockInterface) {
        // 删除关联的场景
        Condition<StandardMockScene> sceneCondition = new Condition<>(StandardMockScene.class);
        sceneCondition.and().andEqual(StandardMockScene::getInterfaceId, mockInterface.getId());
        sceneCondition.and().andEqual(StandardMockScene::getIsDel, IsDelEnum.UN_DEL.getCode());
        List<StandardMockScene> scenes = standardMockSceneMapper.findAllByCondition(sceneCondition);

        if (CollectionUtils.isNotEmpty(scenes)) {
            for (StandardMockScene scene : scenes) {
                scene.setIsDel(IsDelEnum.IS_DEL.getCode());
                scene.setUpdatedAt(null);
                scene.setUpdatedBy(ParameterThreadLocal.getName());
                standardMockSceneMapper.updateByPrimaryKey(scene);
            }
        }

        // 删除接口
        mockInterface.setIsDel(IsDelEnum.IS_DEL.getCode());
        mockInterface.setUpdatedAt(null);
        mockInterface.setUpdatedBy(ParameterThreadLocal.getName());
        standardMockInterfaceMapper.updateByPrimaryKey(mockInterface);
    }

    public StandardMockApplication getStandardMockApplicationDetail(Long id) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("id不能为空！");
        }
        return standardMockApplicationMapper.findByPrimaryKey(id);
    }

    public StandardMockApplication findOneStandardMockApplicationByCondition(String appName, String env, Integer isDel) {
        Condition<StandardMockApplication> condition = new Condition<>(StandardMockApplication.class);
        if (StringUtils.isNotEmpty(appName)) {
            condition.and().andEqual(StandardMockApplication::getAppName, appName);
        }
        if (StringUtils.isNotEmpty(env)) {
            condition.and().andEqual(StandardMockApplication::getEnv, env);
        }
        if (Objects.nonNull(isDel)) {
            condition.and().andEqual(StandardMockApplication::getIsDel, isDel);
        }
        return standardMockApplicationMapper.findOne(condition);
    }
}
