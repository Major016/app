package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.req.CommonConfigAddReq;
import cn.caijiajia.htestconfig.common.req.CommonConfigQueryReq;
import cn.caijiajia.htestconfig.domain.CommonConfig;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.CommonConfigMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 通用配置服务
 */
@Service
@Slf4j
public class CommonConfigService {

    @Resource
    private CommonConfigMapper commonConfigMapper;

    /**
     * 分页查询配置
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 配置分页结果
     */
    public PageInfo<CommonConfig> queryList(CommonConfigQueryReq req, int pageNum, int pageSize) {
        Condition<CommonConfig> condition = new Condition<>(CommonConfig.class);
        if (req != null) {
            // 配置键 - 精确查询
            if (StringUtils.isNotEmpty(req.getConfigKey())) {
                condition.and().andEqual(CommonConfig::getConfigKey, req.getConfigKey());
            }
            // 配置键列表 - IN查询
            if (CollectionUtils.isNotEmpty(req.getConfigKeyList())) {
                condition.and().andIn(CommonConfig::getConfigKey, req.getConfigKeyList());
            }
            // 配置值 - 模糊查询
            if (StringUtils.isNotEmpty(req.getConfigValue())) {
                condition.and().andLike(CommonConfig::getConfigValue, "%" + req.getConfigValue() + "%");
            }
            // 配置描述 - 模糊查询
            if (StringUtils.isNotEmpty(req.getDescription())) {
                condition.and().andLike(CommonConfig::getDescription, "%" + req.getDescription() + "%");
            }
            // 是否启用 - IN查询
            if (CollectionUtils.isNotEmpty(req.getIsEnabledList())) {
                condition.and().andIn(CommonConfig::getIsEnabled, req.getIsEnabledList());
            }
            // 是否删除 - 精确查询（如果未指定，默认查询未删除的记录）
            if (req.getIsDel() != null) {
                condition.and().andEqual(CommonConfig::getIsDel, req.getIsDel());
            } else {
                condition.and().andEqual(CommonConfig::getIsDel, 0);
            }
            // 创建人 - 精确查询
            if (StringUtils.isNotEmpty(req.getCreatedBy())) {
                condition.and().andEqual(CommonConfig::getCreatedBy, req.getCreatedBy());
            }
            // 更新人 - 精确查询
            if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
                condition.and().andEqual(CommonConfig::getUpdatedBy, req.getUpdatedBy());
            }
            // 创建时间范围查询
            if (req.getCreatedAtStart() != null && req.getCreatedAtEnd() != null) {
                condition.and().andBetween(CommonConfig::getCreatedAt, req.getCreatedAtStart(), req.getCreatedAtEnd());
            }
            // 更新时间范围查询
            if (req.getUpdatedAtStart() != null && req.getUpdatedAtEnd() != null) {
                condition.and().andBetween(CommonConfig::getUpdatedAt, req.getUpdatedAtStart(), req.getUpdatedAtEnd());
            }
        } else {
            // 如果req为null，默认过滤未删除的记录
            condition.and().andEqual(CommonConfig::getIsDel, 0);
        }
        Hints<CommonConfig> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<CommonConfig> list = commonConfigMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 根据ID查询配置
     * @param id 主键ID
     * @return 配置信息
     */
    public CommonConfig getById(Long id) {
        return commonConfigMapper.findByPrimaryKey(id);
    }

    /**
     * 根据配置键查询配置
     * @param configKey 配置键
     * @return 配置信息
     */
    public CommonConfig getByConfigKey(String configKey) {
        if (StringUtils.isEmpty(configKey)) {
            return null;
        }
        Condition<CommonConfig> condition = new Condition<>(CommonConfig.class);
        condition.and().andEqual(CommonConfig::getConfigKey, configKey);
        condition.and().andEqual(CommonConfig::getIsDel, 0);
        List<CommonConfig> list = commonConfigMapper.findAllByCondition(condition);
        return CollectionUtils.isNotEmpty(list) ? list.get(0) : null;
    }

    /**
     * 新增配置
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(CommonConfigAddReq req) {
        if (req == null) {
            throw new HTestConfigException("请求参数不能为空！");
        }
        if (StringUtils.isEmpty(req.getConfigKey())) {
            throw new HTestConfigException("配置键不能为空！");
        }
        // 检查配置键是否已存在
        CommonConfig existing = getByConfigKey(req.getConfigKey());
        if (existing != null) {
            throw new HTestConfigException("配置键已存在：" + req.getConfigKey());
        }
        CommonConfig commonConfig = new CommonConfig();
        BeanUtils.copyProperties(req, commonConfig);
        commonConfig.setCreatedBy(ParameterThreadLocal.getName());
        commonConfig.setUpdatedBy(ParameterThreadLocal.getName());
        commonConfig.setIsDel(0);
        if (commonConfig.getIsEnabled() == null) {
            commonConfig.setIsEnabled(1);
        }
        commonConfigMapper.save(commonConfig);
        return commonConfig.getId();
    }

    /**
     * 更新配置
     * @param req 更新参数
     */
    public void update(CommonConfig req) {
        if (req == null) {
            throw new HTestConfigException("请求参数必填！");
        }
        if (req.getId() == null) {
            throw new HTestConfigException("配置ID必填！");
        }
        CommonConfig commonConfig = commonConfigMapper.findByPrimaryKey(req.getId());
        if (commonConfig == null) {
            throw new HTestConfigException("配置不存在，ID：" + req.getId());
        }
        BeanUtils.copyProperties(req, commonConfig, "id", "configKey", "createdBy", "createdAt");
        // 如果更新了配置键，需要检查是否重复
        if (StringUtils.isNotEmpty(req.getConfigKey()) && !req.getConfigKey().equals(commonConfig.getConfigKey())) {
            CommonConfig existing = getByConfigKey(req.getConfigKey());
            if (existing != null && !existing.getId().equals(req.getId())) {
                throw new HTestConfigException("配置键已存在：" + req.getConfigKey());
            }
            commonConfig.setConfigKey(req.getConfigKey());
        }
        // 如果更新了配置值
        if (StringUtils.isNotEmpty(req.getConfigValue())) {
            commonConfig.setConfigValue(req.getConfigValue());
        }
        // 如果更新了配置描述
        if (req.getDescription() != null) {
            commonConfig.setDescription(req.getDescription());
        }
        // 如果更新了是否启用
        if (req.getIsEnabled() != null) {
            commonConfig.setIsEnabled(req.getIsEnabled());
        }
        commonConfig.setUpdatedBy(ParameterThreadLocal.getName());
        commonConfig.setUpdatedAt(null);
        commonConfigMapper.updateByPrimaryKey(commonConfig);
    }

    /**
     * 删除配置（逻辑删除）
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        CommonConfig commonConfig = new CommonConfig();
        commonConfig.setId(id);
        commonConfig.setIsDel(1);
        commonConfig.setUpdatedBy(ParameterThreadLocal.getName());
        commonConfigMapper.updateByPrimaryKey(commonConfig);
    }
}

