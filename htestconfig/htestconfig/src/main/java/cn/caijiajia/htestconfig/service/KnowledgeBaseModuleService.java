package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.vo.KnowledgeBaseModuleVO;
import cn.caijiajia.htestconfig.dto.kb.QueryKnowledgeBaseModuleReq;
import cn.caijiajia.htestconfig.common.req.SaveKnowledgeBaseModuleReq;
import cn.caijiajia.htestconfig.common.req.UpdateKnowledgeBaseModuleReq;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseModule;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFunction;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFeature;
import cn.caijiajia.htestconfig.dto.kb.resp.KnowledgeBaseModuleTreeResp;
import cn.caijiajia.htestconfig.dto.kb.resp.KnowledgeBaseFunctionTreeResp;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseModuleMapper;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseFunctionMapper;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseFeatureMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 知识库模块领域服务
 */
@Service
public class KnowledgeBaseModuleService {

    @Resource
    private KnowledgeBaseModuleMapper knowledgeBaseModuleMapper;

    @Resource
    private KnowledgeBaseFunctionMapper knowledgeBaseFunctionMapper;

    @Resource
    private KnowledgeBaseFeatureMapper knowledgeBaseFeatureMapper;

    /**
     * 分页查询模块列表
     * @param req 查询参数
     * @return 模块分页结果
     */
    public PageInfo<KnowledgeBaseModule> queryList(QueryKnowledgeBaseModuleReq req) {
        Condition<KnowledgeBaseModule> condition = new Condition<>(KnowledgeBaseModule.class);
        if (StringUtils.isNotEmpty(req.getModuleName())) {
            condition.and().andLike(KnowledgeBaseModule::getModuleName, "%" + req.getModuleName() + "%");
        }
        if (req.getModuleType() != null) {
            condition.and().andEqual(KnowledgeBaseModule::getModuleType, req.getModuleType());
        }
        if (req.getModuleStatus() != null) {
            condition.and().andEqual(KnowledgeBaseModule::getModuleStatus, req.getModuleStatus());
        }
        if (req.getProductId() != null) {
            condition.and().andEqual(KnowledgeBaseModule::getProductId, req.getProductId());
        }
        if (StringUtils.isNotEmpty(req.getOwner())) {
            condition.and().andEqual(KnowledgeBaseModule::getOwner, req.getOwner());
        }
        Hints<KnowledgeBaseModule> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<KnowledgeBaseModule> list = knowledgeBaseModuleMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增模块
     * @param req 新增参数
     * @return 新增模块主键ID
     */
    public Long save(SaveKnowledgeBaseModuleReq req) {
        KnowledgeBaseModule record = new KnowledgeBaseModule();
        if (req == null) {
            throw new HTestConfigException("新增参数不能为空");
        }
        if (StringUtils.isEmpty(req.getModuleName())) {
            throw new HTestConfigException("模块名称不能为空");
        }
        if (req.getProductId() == null) {
            throw new HTestConfigException("所属产品ID不能为空");
        }
        if (req.getModuleType() == null) {
            throw new HTestConfigException("模块类型不能为空");
        }
        if (StringUtils.isEmpty(req.getOwner())) {
            req.setOwner(ParameterThreadLocal.getName());
        }
        BeanUtils.copyProperties(req, record);
        record.setCreatedBy(ParameterThreadLocal.getName());
        record.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseModuleMapper.save(record);
        return record.getId();
    }

    /**
     * 更新模块
     * @param id 模块ID
     * @param req 更新参数
     */
    public void update(Long id, UpdateKnowledgeBaseModuleReq req) {
        KnowledgeBaseModule record = new KnowledgeBaseModule();
        if (id == null) {
            throw new HTestConfigException("模块ID不能为空");
        }
        if (req == null) {
            throw new HTestConfigException("修改参数不能为空");
        }
        if (StringUtils.isEmpty(req.getModuleName())) {
            throw new HTestConfigException("模块名称不能为空");
        }
        if (req.getProductId() == null) {
            throw new HTestConfigException("所属产品ID不能为空");
        }
        if (req.getModuleType() == null) {
            throw new HTestConfigException("模块类型不能为空");
        }
        BeanUtils.copyProperties(req, record);
        record.setId(id);
        record.setUpdatedBy(ParameterThreadLocal.getName());
        record.setUpdatedAt(null);
        knowledgeBaseModuleMapper.updateByPrimaryKey(record);
    }

    /**
     * 根据ID查询模块详情
     * @param id 模块ID
     * @return 模块详情VO
     */
    public KnowledgeBaseModule getById(Long id) {
        if (id == null) {
            throw new HTestConfigException("模块ID不能为空");
        }
        return knowledgeBaseModuleMapper.findByPrimaryKey(id);
    }

    /**
     * 根据ID删除模块
     * @param id 模块ID
     */
    public void deleteById(Long id) {
        if (id == null) {
            throw new HTestConfigException("模块ID不能为空");
        }
        // 逻辑删除
        KnowledgeBaseModule record = new KnowledgeBaseModule();
        record.setId(id);
        record.setModuleStatus(0);
        record.setUpdatedBy(ParameterThreadLocal.getName());
        record.setUpdatedAt(null);
        knowledgeBaseModuleMapper.updateByPrimaryKey(record);
    }

    /**
     * 查询模块-功能-功能点三级树结构
     * @param productId 产品ID（必填）
     * @param moduleName 模块名（可选，模糊查询）
     * @param functionName 功能名（可选，模糊查询）
     * @return 模块树列表
     */
    public List<KnowledgeBaseModuleTreeResp> getModuleFunctionFeatureTree(Long productId, String moduleName, String functionName) {
        if (productId == null) {
            throw new HTestConfigException("产品ID不能为空");
        }

        // 1. 查询模块列表
        Condition<KnowledgeBaseModule> moduleCondition = new Condition<>(KnowledgeBaseModule.class);
        moduleCondition.and().andEqual(KnowledgeBaseModule::getProductId, productId);
        moduleCondition.and().andEqual(KnowledgeBaseModule::getModuleStatus, 1); // 只查询有效的模块
        
        if (StringUtils.isNotEmpty(moduleName)) {
            moduleCondition.and().andLike(KnowledgeBaseModule::getModuleName, "%" + moduleName + "%");
        }
        
        List<KnowledgeBaseModule> modules = knowledgeBaseModuleMapper.findAllByCondition(moduleCondition);
        
        if (modules.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 获取所有模块ID
        List<Long> moduleIds = modules.stream()
                .map(KnowledgeBaseModule::getId)
                .collect(Collectors.toList());

        // 3. 查询功能列表
        Condition<KnowledgeBaseFunction> functionCondition = new Condition<>(KnowledgeBaseFunction.class);
        functionCondition.and().andIn(KnowledgeBaseFunction::getModuleId, moduleIds);
        functionCondition.and().andEqual(KnowledgeBaseFunction::getFunctionStatus, 1); // 只查询有效的功能
        
        if (StringUtils.isNotEmpty(functionName)) {
            functionCondition.and().andLike(KnowledgeBaseFunction::getFunctionName, "%" + functionName + "%");
        }
        
        List<KnowledgeBaseFunction> functions = knowledgeBaseFunctionMapper.findAllByCondition(functionCondition);

        // 4. 如果指定了功能名，需要过滤出包含匹配功能的模块
        if (StringUtils.isNotEmpty(functionName) && !functions.isEmpty()) {
            List<Long> matchedModuleIds = functions.stream()
                    .map(KnowledgeBaseFunction::getModuleId)
                    .distinct()
                    .collect(Collectors.toList());
            modules = modules.stream()
                    .filter(module -> matchedModuleIds.contains(module.getId()))
                    .collect(Collectors.toList());
        }

        // 5. 获取所有功能ID
        List<Long> functionIds = functions.stream()
                .map(KnowledgeBaseFunction::getId)
                .collect(Collectors.toList());

        // 6. 查询功能点列表
        List<KnowledgeBaseFeature> features = new ArrayList<>();
        if (!functionIds.isEmpty()) {
            Condition<KnowledgeBaseFeature> featureCondition = new Condition<>(KnowledgeBaseFeature.class);
            featureCondition.and().andIn(KnowledgeBaseFeature::getFunctionId, functionIds);
            features = knowledgeBaseFeatureMapper.findAllByCondition(featureCondition);
        }

        // 7. 构建树结构
        List<KnowledgeBaseModuleTreeResp> moduleTreeList = new ArrayList<>();
        
        // 按模块ID分组功能
        Map<Long, List<KnowledgeBaseFunction>> functionMap = functions.stream()
                .collect(Collectors.groupingBy(KnowledgeBaseFunction::getModuleId));
        
        // 按功能ID分组功能点
        Map<Long, List<KnowledgeBaseFeature>> featureMap = features.stream()
                .collect(Collectors.groupingBy(KnowledgeBaseFeature::getFunctionId));

        for (KnowledgeBaseModule module : modules) {
            KnowledgeBaseModuleTreeResp moduleTree = new KnowledgeBaseModuleTreeResp();
            BeanUtils.copyProperties(module, moduleTree);
            
            // 获取该模块下的功能
            List<KnowledgeBaseFunction> moduleFunctions = functionMap.getOrDefault(module.getId(), new ArrayList<>());
            List<KnowledgeBaseFunctionTreeResp> functionTreeList = new ArrayList<>();
            
            for (KnowledgeBaseFunction function : moduleFunctions) {
                KnowledgeBaseFunctionTreeResp functionTree = new KnowledgeBaseFunctionTreeResp();
                BeanUtils.copyProperties(function, functionTree);
                
                // 获取该功能下的功能点
                List<KnowledgeBaseFeature> functionFeatures = featureMap.getOrDefault(function.getId(), new ArrayList<>());
                functionTree.setChildren(functionFeatures);
                
                functionTreeList.add(functionTree);
            }
            
            moduleTree.setChildren(functionTreeList);
            moduleTreeList.add(moduleTree);
        }

        return moduleTreeList;
    }
}


