package cn.caijiajia.htestconfig.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestconfig.common.resp.CommonResp;
import cn.caijiajia.htestconfig.common.vo.ProductInfoVo;
import cn.caijiajia.htestconfig.comp.ProductPortalComp;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseProduct;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseModule;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFunction;
import cn.caijiajia.htestconfig.domain.KnowledgeBaseFeature;
import cn.caijiajia.htestconfig.dto.kb.resp.KnowledgeBaseProductTreeResp;
import cn.caijiajia.htestconfig.dto.kb.resp.KnowledgeBaseModuleTreeResp;
import cn.caijiajia.htestconfig.dto.kb.resp.KnowledgeBaseFunctionTreeResp;
import cn.caijiajia.htestconfig.exception.HTestConfigException;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseProductMapper;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseModuleMapper;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseFunctionMapper;
import cn.caijiajia.htestconfig.mapper.KnowledgeBaseFeatureMapper;
import cn.caijiajia.htestconfig.utils.CommonRespUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class KnowledgeBaseProductService {

    @Resource
    private KnowledgeBaseProductMapper knowledgeBaseProductMapper;

    @Resource
    private ProductPortalComp productPortalComp;

    @Resource
    private ProductSyncStatusService productSyncStatusService;

    @Resource
    private KnowledgeBaseModuleMapper knowledgeBaseModuleMapper;

    @Resource
    private KnowledgeBaseFunctionMapper knowledgeBaseFunctionMapper;

    @Resource
    private KnowledgeBaseFeatureMapper knowledgeBaseFeatureMapper;

    public PageInfo<KnowledgeBaseProduct> listAll() {
        Condition<KnowledgeBaseProduct> condition = new Condition<>(KnowledgeBaseProduct.class);
        // TO_PUBLISH-待发布|PUBLISHED-已发布|OFFLINE_APPROVING-下线审批中|OFFLINE-已下线|PUBLISHED_APPROVING-发布审批中
        // 默认"TO_PUBLISH", "PUBLISHED", "PUBLISHED_APPROVING"
        condition.and().andIn(KnowledgeBaseProduct::getProductStatus, ImmutableList.of("TO_PUBLISH", "PUBLISHED", "PUBLISHED_APPROVING"));
        List<KnowledgeBaseProduct> list = knowledgeBaseProductMapper.findAllByCondition(condition);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 分页查询产品
     * @param req 查询参数
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 产品分页结果
     */
    public PageInfo<KnowledgeBaseProduct> queryList(KnowledgeBaseProduct req, int pageNum, int pageSize) {
        Condition<KnowledgeBaseProduct> condition = new Condition<>(KnowledgeBaseProduct.class);
        if (req != null) {
            if (StringUtils.isNotEmpty(req.getProductCode())) {
                condition.and().andEqual(KnowledgeBaseProduct::getProductCode, req.getProductCode());
            }
            if (StringUtils.isNotEmpty(req.getProductName())) {
                condition.and().andLike(KnowledgeBaseProduct::getProductName, "%" + req.getProductName() + "%");
            }
            if (StringUtils.isNotEmpty(req.getProductLine())) {
                condition.and().andEqual(KnowledgeBaseProduct::getProductLine, req.getProductLine());
            }
            if (StringUtils.isNotEmpty(req.getProductStatus())) {
                condition.and().andEqual(KnowledgeBaseProduct::getProductStatus, req.getProductStatus());
            }
        }
        Hints<KnowledgeBaseProduct> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        PageHelper.startPage(pageNum, pageSize);
        List<KnowledgeBaseProduct> list = knowledgeBaseProductMapper.findAllByConditionHints(condition, hints);
        return CommonRespUtil.buildPageResult(list);
    }

    /**
     * 新增产品
     * @param req 新增参数
     * @return 新增主键ID
     */
    public Long save(KnowledgeBaseProduct req) {
        req.setCreatedBy(ParameterThreadLocal.getName());
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseProductMapper.save(req);
        return req.getId();
    }

    /**
     * 更新产品
     * @param id 主键ID
     * @param req 更新参数
     */
    public void update(Long id, KnowledgeBaseProduct req) {
        req.setId(id);
        req.setUpdatedBy(ParameterThreadLocal.getName());
        knowledgeBaseProductMapper.updateByPrimaryKey(req);
    }

    /**
     * 根据ID查询产品树形结构
     * @param id 主键ID
     * @return 产品树形结构
     */
    public KnowledgeBaseProductTreeResp getById(Long id) {
        // 1. 查询产品基本信息
        KnowledgeBaseProduct product = knowledgeBaseProductMapper.findByPrimaryKey(id);
        if (product == null) {
            throw new HTestConfigException("产品不存在");
        }

        // 2. 构建树形响应对象
        KnowledgeBaseProductTreeResp treeResp = new KnowledgeBaseProductTreeResp();
        BeanUtils.copyProperties(product, treeResp);

        // 3. 查询并构建模块树
        List<KnowledgeBaseModuleTreeResp> moduleTreeList = buildModuleTree(product.getId());
        treeResp.setChildren(moduleTreeList);

        return treeResp;
    }

    /**
     * 构建模块树
     * @param productId 产品ID
     * @return 模块树列表
     */
    private List<KnowledgeBaseModuleTreeResp> buildModuleTree(Long productId) {
        // 查询该产品下的所有模块
        Condition<KnowledgeBaseModule> condition = new Condition<>(KnowledgeBaseModule.class);
        condition.and().andEqual(KnowledgeBaseModule::getProductId, productId);
        condition.and().andEqual(KnowledgeBaseModule::getModuleStatus, 1); // 只查询有效的模块
        
        List<KnowledgeBaseModule> modules = knowledgeBaseModuleMapper.findAllByCondition(condition);
        
        List<KnowledgeBaseModuleTreeResp> moduleTreeList = new ArrayList<>();
        for (KnowledgeBaseModule module : modules) {
            KnowledgeBaseModuleTreeResp moduleTree = new KnowledgeBaseModuleTreeResp();
            BeanUtils.copyProperties(module, moduleTree);
            
            // 构建功能树
            List<KnowledgeBaseFunctionTreeResp> functionTreeList = buildFunctionTree(module.getId());
            moduleTree.setChildren(functionTreeList);
            
            moduleTreeList.add(moduleTree);
        }
        
        return moduleTreeList;
    }

    /**
     * 构建功能树
     * @param moduleId 模块ID
     * @return 功能树列表
     */
    private List<KnowledgeBaseFunctionTreeResp> buildFunctionTree(Long moduleId) {
        // 查询该模块下的所有功能
        Condition<KnowledgeBaseFunction> condition = new Condition<>(KnowledgeBaseFunction.class);
        condition.and().andEqual(KnowledgeBaseFunction::getModuleId, moduleId);
        condition.and().andEqual(KnowledgeBaseFunction::getFunctionStatus, 1); // 只查询有效的功能
        
        List<KnowledgeBaseFunction> functions = knowledgeBaseFunctionMapper.findAllByCondition(condition);
        
        List<KnowledgeBaseFunctionTreeResp> functionTreeList = new ArrayList<>();
        for (KnowledgeBaseFunction function : functions) {
            KnowledgeBaseFunctionTreeResp functionTree = new KnowledgeBaseFunctionTreeResp();
            BeanUtils.copyProperties(function, functionTree);
            
            // 构建特性列表
            List<KnowledgeBaseFeature> features = buildFeatureList(function.getId());
            functionTree.setChildren(features);
            
            functionTreeList.add(functionTree);
        }
        
        return functionTreeList;
    }

    /**
     * 构建特性列表
     * @param functionId 功能ID
     * @return 特性列表
     */
    private List<KnowledgeBaseFeature> buildFeatureList(Long functionId) {
        // 查询该功能下的所有特性
        Condition<KnowledgeBaseFeature> condition = new Condition<>(KnowledgeBaseFeature.class);
        condition.and().andEqual(KnowledgeBaseFeature::getFunctionId, functionId);
        
        return knowledgeBaseFeatureMapper.findAllByCondition(condition);
    }

    /**
     * 根据ID删除产品
     * @param id 主键ID
     */
    public void deleteById(Long id) {
        knowledgeBaseProductMapper.deleteByPrimaryKey(id);
    }

    /**
     * 异步同步数字产品目录产品
     */
    @Async("productSyncExecutor")
    public CompletableFuture<String> asyncProduct() {
        log.info("开始异步同步产品信息");
        long startTime = System.currentTimeMillis();
        
        // 检查是否已有同步任务在运行
        if (productSyncStatusService.isRunning()) {
            log.warn("已有同步任务在运行中，跳过本次同步");
            return CompletableFuture.completedFuture("已有同步任务在运行中，请稍后再试");
        }
        
        // 开始同步状态管理
        productSyncStatusService.startSync();
        
        try {
            // 1. 获取产品门户的产品信息
            List<ProductInfoVo> productInfoList = productPortalComp.listProductInfo();
            if (CollectionUtils.isEmpty(productInfoList)) {
                log.warn("从产品门户获取的产品信息为空");
                productSyncStatusService.syncSuccess(0, 0, 0, 0);
                return CompletableFuture.completedFuture("同步完成：产品门户数据为空");
            }
            log.info("从产品门户获取到{}条产品信息", productInfoList.size());
            
            // 2. 获取本地数据库中的产品信息
            List<KnowledgeBaseProduct> localProductList = knowledgeBaseProductMapper.findAll();
            log.info("本地数据库中有{}条产品信息", localProductList.size());
            
            // 3. 构建本地产品映射（以产品编码为key）
            Map<String, KnowledgeBaseProduct> localProductMap = localProductList.stream()
                    .collect(Collectors.toMap(
                            KnowledgeBaseProduct::getProductCode,
                            product -> product,
                            (existing, replacement) -> existing
                    ));
            
            // 4. 同步处理
            SyncResult syncResult = processProductSync(productInfoList, localProductMap);
            
            // 5. 更新同步状态为成功
            productSyncStatusService.syncSuccess(
                productInfoList.size(), 
                syncResult.getAddedCount(), 
                syncResult.getUpdatedCount(), 
                syncResult.getDeletedCount()
            );
            
            // 6. 记录同步结果
            long endTime = System.currentTimeMillis();
            String resultMessage = String.format("同步完成：新增%d条，更新%d条，删除%d条，耗时%dms", 
                    syncResult.getAddedCount(), syncResult.getUpdatedCount(), 
                    syncResult.getDeletedCount(), endTime - startTime);
            
            log.info(resultMessage);
            return CompletableFuture.completedFuture(resultMessage);
            
        } catch (Exception e) {
            log.error("异步同步产品信息失败", e);
            productSyncStatusService.syncFailed(e.getMessage());
            return CompletableFuture.completedFuture("同步失败：" + e.getMessage());
        }
    }
    
    /**
     * 处理产品同步逻辑
     * 
     * @param productInfoList 产品门户数据
     * @param localProductMap 本地产品映射
     * @return 同步结果
     */
    private SyncResult processProductSync(List<ProductInfoVo> productInfoList, 
                                        Map<String, KnowledgeBaseProduct> localProductMap) {
        SyncResult result = new SyncResult();
        List<KnowledgeBaseProduct> toAdd = new ArrayList<>();
        List<KnowledgeBaseProduct> toUpdate = new ArrayList<>();
        List<Long> toDelete = new ArrayList<>();
        
        // 处理新增和更新
        for (ProductInfoVo productInfo : productInfoList) {
            String productCode = productInfo.getProductKey();
            if (StringUtils.isEmpty(productCode)) {
                log.warn("产品编码为空，跳过处理：{}", productInfo);
                continue;
            }
            
            KnowledgeBaseProduct localProduct = localProductMap.get(productCode);
            if (localProduct == null) {
                // 新增产品
                KnowledgeBaseProduct newProduct = convertToKnowledgeBaseProduct(productInfo);
                toAdd.add(newProduct);
                result.incrementAddedCount();
            } else {
                // 检查是否需要更新
                if (needUpdate(localProduct, productInfo)) {
                    updateProductFromPortal(localProduct, productInfo);
                    toUpdate.add(localProduct);
                    result.incrementUpdatedCount();
                }
            }
        }
        
        // 处理删除（本地存在但产品门户不存在的产品）
        for (KnowledgeBaseProduct localProduct : localProductMap.values()) {
            boolean existsInPortal = productInfoList.stream()
                    .anyMatch(p -> StringUtils.equals(p.getProductKey(), localProduct.getProductCode()));
            if (!existsInPortal) {
                toDelete.add(localProduct.getId());
                result.incrementDeletedCount();
            }
        }
        
        // 批量执行数据库操作
        if (!toAdd.isEmpty()) {
            batchAddProducts(toAdd);
        }
        if (!toUpdate.isEmpty()) {
            batchUpdateProducts(toUpdate);
        }
        if (!toDelete.isEmpty()) {
            batchDeleteProducts(toDelete);
        }
        
        return result;
    }
    
    /**
     * 将产品门户数据转换为知识库产品实体
     */
    private KnowledgeBaseProduct convertToKnowledgeBaseProduct(ProductInfoVo productInfo) {
        KnowledgeBaseProduct product = new KnowledgeBaseProduct();
        product.setProductCode(productInfo.getProductKey());
        product.setProductName(productInfo.getProductName());
        product.setProductLine(productInfo.getProductLineName());
        product.setProductStatus(productInfo.getProductStatus());
        product.setCreatedBy("SYSTEM");
        product.setUpdatedBy("SYSTEM");
        product.setCreatedAt(null);
        product.setUpdatedAt(null);
        return product;
    }
    
    /**
     * 检查是否需要更新
     */
    private boolean needUpdate(KnowledgeBaseProduct localProduct, ProductInfoVo productInfo) {
        return !StringUtils.equals(localProduct.getProductName(), productInfo.getProductName()) ||
               !StringUtils.equals(localProduct.getProductLine(), productInfo.getProductLineName()) ||
               !StringUtils.equals(localProduct.getProductStatus(), productInfo.getProductStatus());
    }
    
    /**
     * 从产品门户数据更新本地产品
     */
    private void updateProductFromPortal(KnowledgeBaseProduct localProduct, ProductInfoVo productInfo) {
        localProduct.setProductName(productInfo.getProductName());
        localProduct.setProductLine(productInfo.getProductLineName());
        localProduct.setProductStatus(productInfo.getProductStatus());
        localProduct.setUpdatedBy("SYSTEM");
        localProduct.setUpdatedAt(null);
    }
    
    /**
     * 批量新增产品
     */
    private void batchAddProducts(List<KnowledgeBaseProduct> products) {
        try {
            for (KnowledgeBaseProduct product : products) {
                knowledgeBaseProductMapper.save(product);
            }
            log.info("批量新增{}条产品成功", products.size());
        } catch (Exception e) {
            log.error("批量新增产品失败", e);
            throw e;
        }
    }
    
    /**
     * 批量更新产品
     */
    private void batchUpdateProducts(List<KnowledgeBaseProduct> products) {
        try {
            for (KnowledgeBaseProduct product : products) {
                knowledgeBaseProductMapper.updateByPrimaryKey(product);
            }
            log.info("批量更新{}条产品成功", products.size());
        } catch (Exception e) {
            log.error("批量更新产品失败", e);
            throw e;
        }
    }
    
    /**
     * 批量删除产品
     */
    private void batchDeleteProducts(List<Long> productIds) {
        try {
            for (Long id : productIds) {
                knowledgeBaseProductMapper.deleteByPrimaryKey(id);
            }
            log.info("批量删除{}条产品成功", productIds.size());
        } catch (Exception e) {
            log.error("批量删除产品失败", e);
            throw e;
        }
    }

    /**
     * 同步结果统计类
     */
    @Getter
    private static class SyncResult {
        private int addedCount = 0;
        private int updatedCount = 0;
        private int deletedCount = 0;
        
        public void incrementAddedCount() {
            addedCount++;
        }
        
        public void incrementUpdatedCount() {
            updatedCount++;
        }
        
        public void incrementDeletedCount() {
            deletedCount++;
        }

    }
}


