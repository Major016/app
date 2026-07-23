package cn.caijiajia.htestconfig.comp;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.htestconfig.common.resp.ProductInfoResp;
import cn.caijiajia.htestconfig.common.vo.ProductInfoVo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 产品门户组件
 * 负责与产品门户服务进行交互，获取产品信息
 * 
 * @author chenjincheng
 * @date 2028/08/27
 */
@Service
@Slf4j
public class ProductPortalComp {

    @Resource
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /**
     * 产品列表接口URL模板
     */
    private static final String PRODUCT_LIST_URL_TEMPLATE = "/productportal/product/list";
    
    /**
     * 默认分页大小
     */
    private static final int DEFAULT_PAGE_SIZE = 1000;
    
    /**
     * 默认页码
     */
    private static final int DEFAULT_PAGE_NUM = 1;

    /**
     * 获取产品信息列表
     * 
     * @return 产品信息列表，如果获取失败或列表为空则返回空列表
     */
    public List<ProductInfoVo> listProductInfo() {
        return listProductInfo(DEFAULT_PAGE_NUM, DEFAULT_PAGE_SIZE);
    }

    /**
     * 获取产品信息列表（支持分页）
     * 
     * @param pageNum 页码，从1开始
     * @param pageSize 每页大小
     * @return 产品信息列表，如果获取失败或列表为空则返回空列表
     */
    public List<ProductInfoVo> listProductInfo(int pageNum, int pageSize) {
        try {
            log.info("开始获取产品信息列表，页码：{}，每页大小：{}", pageNum, pageSize);
            
            // 构建请求参数
            Map<String, Object> requestBody = buildRequestBody(pageNum, pageSize);
            
            // 发送HTTP请求
            String responseStr = sendHttpRequest(requestBody);
            
            // 解析响应
            ProductInfoResp productInfoResp = parseResponse(responseStr);
            
            // 返回结果
            List<ProductInfoVo> result = extractProductList(productInfoResp);
            
            log.info("成功获取产品信息列表，共{}条记录", result.size());
            return result;
            
        } catch (Exception e) {
            log.error("获取产品信息列表失败，页码：{}，每页大小：{}", pageNum, pageSize, e);
            return Collections.emptyList();
        }
    }

    /**
     * 构建请求体
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 请求体Map
     */
    private Map<String, Object> buildRequestBody(int pageNum, int pageSize) {
        Map<String, Object> body = new HashMap<>();
        body.put("pageNum", pageNum);
        body.put("pageSize", pageSize);
        return body;
    }

    /**
     * 发送HTTP请求
     * 
     * @param requestBody 请求体
     * @return 响应字符串
     */
    private String sendHttpRequest(Map<String, Object> requestBody) {
        String requestBodyStr = JSON.toJSONString(requestBody);
        log.debug("发送产品列表请求，请求体：{}", requestBodyStr);
        
        return httpClientServiceTemplate.doPostJson(
            "productportal", 
            PRODUCT_LIST_URL_TEMPLATE, 
            requestBodyStr, 
            null, 
            null
        );
    }

    /**
     * 解析响应
     * 
     * @param responseStr 响应字符串
     * @return 产品信息响应对象
     */
    private ProductInfoResp parseResponse(String responseStr) {
        log.debug("收到产品列表响应：{}", responseStr);
        return JSON.parseObject(responseStr, ProductInfoResp.class);
    }

    /**
     * 提取产品列表
     * 
     * @param productInfoResp 产品信息响应对象
     * @return 产品信息列表
     */
    private List<ProductInfoVo> extractProductList(ProductInfoResp productInfoResp) {
        if (productInfoResp == null) {
            log.warn("产品信息响应对象为空");
            return Collections.emptyList();
        }
        
        List<ProductInfoVo> productList = productInfoResp.getList();
        if (CollectionUtils.isEmpty(productList)) {
            log.warn("产品信息列表为空");
            return Collections.emptyList();
        }
        log.info("productList: {}", productList);
        return productList;
    }
}
