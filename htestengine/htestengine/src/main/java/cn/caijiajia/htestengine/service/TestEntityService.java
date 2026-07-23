package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.dto.api.ApiInfo;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestauto.dto.enums.TestEntityTypeEnum;
import cn.caijiajia.htestengine.domain.TestEntity;
import cn.caijiajia.htestengine.mapper.TestEntityMapper;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author chenxiao
 * @date 2024/5/8
 */
@Service
public class TestEntityService {

    @Resource
    private TestEntityMapper testEntityMapper;

    /** 根据类型和key查询
     * @param typeEnum 类型
     * @param key apiId或者模板ID
     * @param version api版本，例如：V1.0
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

    public TestEntity getByKeyAndVersion(Integer type, String key, String version) {
        Condition<TestEntity> condition = new Condition<>(TestEntity.class);
        condition.and().andEqual(TestEntity::getType, type);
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
}
