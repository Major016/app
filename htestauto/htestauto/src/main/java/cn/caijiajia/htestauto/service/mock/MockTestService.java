package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.domain.StandardMockApplication;
import cn.caijiajia.htestauto.domain.StandardMockInterface;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import cn.caijiajia.htestauto.dto.enums.IsDelEnum;
import cn.caijiajia.htestauto.mapper.StandardMockApplicationMapper;
import cn.caijiajia.htestauto.mapper.StandardMockInterfaceMapper;
import cn.caijiajia.htestauto.mapper.StandardMockSceneMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MockTestService {

    @Resource
    private StandardMockApplicationMapper standardMockApplicationMapper;

    @Resource
    private StandardMockInterfaceMapper standardMockInterfaceMapper;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    /**
     * 删除三个表中 isDel=1 的脏数据
     */
    public void deleteDirtyData() {
        log.info("开始删除 isDel=1 的脏数据");

        // 删除 standard_mock_scene 表中 isDel=1 的数据
        Condition<StandardMockScene> sceneCondition = new Condition<>(StandardMockScene.class);
        sceneCondition.and().andEqual(StandardMockScene::getIsDel, IsDelEnum.IS_DEL.getCode());
        int sceneDeletedCount = standardMockSceneMapper.delete(sceneCondition);
        log.info("删除 standard_mock_scene 表中 isDel=1 的数据，共删除 {} 条", sceneDeletedCount);

        // 删除 standard_mock_interface 表中 isDel=1 的数据
        Condition<StandardMockInterface> interfaceCondition = new Condition<>(StandardMockInterface.class);
        interfaceCondition.and().andEqual(StandardMockInterface::getIsDel, IsDelEnum.IS_DEL.getCode());
        int interfaceDeletedCount = standardMockInterfaceMapper.delete(interfaceCondition);
        log.info("删除 standard_mock_interface 表中 isDel=1 的数据，共删除 {} 条", interfaceDeletedCount);

        // 删除 standard_mock_application 表中 isDel=1 的数据
        Condition<StandardMockApplication> applicationCondition = new Condition<>(StandardMockApplication.class);
        applicationCondition.and().andEqual(StandardMockApplication::getIsDel, IsDelEnum.IS_DEL.getCode());
        int applicationDeletedCount = standardMockApplicationMapper.delete(applicationCondition);
        log.info("删除 standard_mock_application 表中 isDel=1 的数据，共删除 {} 条", applicationDeletedCount);

        log.info("脏数据删除完成，共删除 scene: {} 条, interface: {} 条, application: {} 条",
                sceneDeletedCount, interfaceDeletedCount, applicationDeletedCount);
    }

    /**
     * 删除更新人为"陈金成"的接口，并将这些接口下的所有场景也删除
     */
    public void deleteInterfacesByUpdatedBy(String updatedBy) {
        log.info("开始删除更新人为'{}'的接口及其关联的场景", updatedBy);

        // 查询更新人为"陈金成"的接口列表
        Condition<StandardMockInterface> interfaceCondition = new Condition<>(StandardMockInterface.class);
        interfaceCondition.and().andEqual(StandardMockInterface::getUpdatedBy, updatedBy);
        List<StandardMockInterface> interfaces = standardMockInterfaceMapper.findAllByCondition(interfaceCondition);

        if (CollectionUtils.isEmpty(interfaces)) {
            log.info("未找到更新人为'{}'的接口", updatedBy);
            return;
        }

        // 获取接口ID列表
        List<Long> interfaceIds = interfaces.stream()
                .map(StandardMockInterface::getId)
                .collect(Collectors.toList());

        log.info("找到更新人为'{}'的接口 {} 个，接口ID列表: {}", updatedBy, interfaces.size(), interfaceIds);

        // 删除这些接口下的所有场景
        Condition<StandardMockScene> sceneCondition = new Condition<>(StandardMockScene.class);
        sceneCondition.and().andIn(StandardMockScene::getInterfaceId, interfaceIds);
        int sceneDeletedCount = standardMockSceneMapper.delete(sceneCondition);
        log.info("删除接口下的场景，共删除 {} 条", sceneDeletedCount);

        // 删除这些接口本身
        int interfaceDeletedCount = standardMockInterfaceMapper.delete(interfaceCondition);
        log.info("删除更新人为'{}'的接口，共删除 {} 条", updatedBy, interfaceDeletedCount);

        log.info("删除完成，共删除接口: {} 条, 场景: {} 条", interfaceDeletedCount, sceneDeletedCount);
    }

    /**
     * 删除场景表中接口ID在接口表中不存在的场景数据
     */
    public void deleteScenesWithInvalidInterfaceId() {
        log.info("开始清理场景表中引用不存在接口的场景数据");

        // 查询所有有效的接口ID
        List<StandardMockInterface> allInterfaces = standardMockInterfaceMapper.findAllByCondition(new Condition<>(StandardMockInterface.class));
        Set<Long> validInterfaceIds = allInterfaces.stream()
                .map(StandardMockInterface::getId)
                .collect(Collectors.toSet());

        log.info("接口表中共有 {} 个有效接口", validInterfaceIds.size());

        // 查询所有场景
        List<StandardMockScene> allScenes = standardMockSceneMapper.findAllByCondition(new Condition<>(StandardMockScene.class));
        log.info("场景表中共有 {} 个场景", allScenes.size());

        // 找出 interface_id 在接口表中不存在的场景
        List<StandardMockScene> invalidScenes = allScenes.stream()
                .filter(scene -> {
                    Long interfaceId = scene.getInterfaceId();
                    // interface_id 为 null 或者不在有效接口ID集合中，则认为是无效的
                    return interfaceId == null || !validInterfaceIds.contains(interfaceId);
                })
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(invalidScenes)) {
            log.info("未找到无效的场景数据");
            return;
        }

        log.info("找到 {} 个无效的场景数据（接口ID不存在或为null）", invalidScenes.size());

        // 获取无效场景的ID列表
        List<Long> invalidSceneIds = invalidScenes.stream()
                .map(StandardMockScene::getId)
                .collect(Collectors.toList());

        // 删除这些无效的场景
        Condition<StandardMockScene> deleteCondition = new Condition<>(StandardMockScene.class);
        deleteCondition.and().andIn(StandardMockScene::getId, invalidSceneIds);
        int deletedCount = standardMockSceneMapper.delete(deleteCondition);

        log.info("删除完成，共删除 {} 个无效的场景数据", deletedCount);
    }

    /**
     * 删除接口表中应用ID在应用表中不存在的接口数据
     */
    public void deleteInterfacesWithInvalidApplicationId() {
        log.info("开始清理接口表中引用不存在应用的接口数据");

        // 查询所有有效的应用ID
        List<StandardMockApplication> allApplications = standardMockApplicationMapper.findAllByCondition(new Condition<>(StandardMockApplication.class));
        Set<Long> validApplicationIds = allApplications.stream()
                .map(StandardMockApplication::getId)
                .collect(Collectors.toSet());

        log.info("应用表中共有 {} 个有效应用", validApplicationIds.size());

        // 查询所有接口
        List<StandardMockInterface> allInterfaces = standardMockInterfaceMapper.findAllByCondition(new Condition<>(StandardMockInterface.class));
        log.info("接口表中共有 {} 个接口", allInterfaces.size());

        // 找出 application_id 在应用表中不存在的接口
        List<StandardMockInterface> invalidInterfaces = allInterfaces.stream()
                .filter(interfaceItem -> {
                    Long applicationId = interfaceItem.getApplicationId();
                    // application_id 为 null 或者不在有效应用ID集合中，则认为是无效的
                    return applicationId == null || !validApplicationIds.contains(applicationId);
                })
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(invalidInterfaces)) {
            log.info("未找到无效的接口数据");
            return;
        }

        log.info("找到 {} 个无效的接口数据（应用ID不存在或为null）", invalidInterfaces.size());

        // 获取无效接口的ID列表
        List<Long> invalidInterfaceIds = invalidInterfaces.stream()
                .map(StandardMockInterface::getId)
                .collect(Collectors.toList());

        // 先删除这些接口下的所有场景
        Condition<StandardMockScene> sceneCondition = new Condition<>(StandardMockScene.class);
        sceneCondition.and().andIn(StandardMockScene::getInterfaceId, invalidInterfaceIds);
        int sceneDeletedCount = standardMockSceneMapper.delete(sceneCondition);
        log.info("删除无效接口下的场景，共删除 {} 条", sceneDeletedCount);

        // 删除这些无效的接口
        Condition<StandardMockInterface> deleteCondition = new Condition<>(StandardMockInterface.class);
        deleteCondition.and().andIn(StandardMockInterface::getId, invalidInterfaceIds);
        int deletedCount = standardMockInterfaceMapper.delete(deleteCondition);

        log.info("删除完成，共删除 {} 个无效的接口数据，以及 {} 个关联的场景数据", deletedCount, sceneDeletedCount);
    }
}
