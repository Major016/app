package cn.caijiajia.htestauto.controller.mock;


import cn.caijiajia.htestauto.common.req.mock.MockRequest;
import cn.caijiajia.htestauto.common.resp.MockGrayScaleConfig;
import cn.caijiajia.htestauto.common.resp.StandardMockGrayScaleConfig;
import cn.caijiajia.htestauto.enums.MethodEnum;
import cn.caijiajia.htestauto.service.mock.MockConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 标准Mock配置控制器
 * 提供Mock URL构建、灰度配置以及Mock响应获取等功能
 */
@RestController
@RequestMapping("/standard/mock/config")
public class StandardMockConfigController {

    @Resource
    private MockConfigService mockConfigService;

    /**
     * 构建Mock URL
     * @param req 请求体内容
     * @return 构建好的Mock URL
     */
    @PostMapping(value = "/build/mock/url")
    public String buildMockUrl(@RequestBody String req) {
        return mockConfigService.buildMockUrl(req);
    }

    /**
     * 获取Mock灰度配置信息
     * @return Mock灰度配置对象
     */
    @GetMapping(value = "/gray/scale/config")
    public MockGrayScaleConfig getMockGrayScale() {
        return mockConfigService.getMockGrayScaleConfigV2();
    }

    /**
     * 清除Mock灰度配置缓存
     * 当配置发生变化时调用此接口刷新缓存
     * @return 清除结果
     */
    @DeleteMapping(value = "/gray/scale/config/cache")
    public ResponseEntity<String> clearMockGrayScaleConfigCache() {
        mockConfigService.clearMockGrayScaleConfigCache();
        return ResponseEntity.ok("Mock灰度配置缓存已清除");
    }
    /**
     * 处理POST请求的Mock响应
     * @param appName 应用名称
     * @param sceneId 场景ID
     * @param reqBody 请求体内容
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @PostMapping("/get/{sceneId}/{logId}/{appName}/**")
    public ResponseEntity<String> getMockRespPost(@PathVariable String appName,
                                                  @PathVariable Long sceneId,
                                                  @PathVariable Long  logId,
                                                  @RequestBody(required = false) String reqBody,
                                                  HttpServletRequest request) {
        return mockConfigService.getMockRespPostOrPut(appName, sceneId, logId, reqBody, request, MethodEnum.POST.getMethod());
    }

    /**
     * 处理GET请求的Mock响应
     * @param appName 应用名称
     * @param sceneId 场景ID
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @GetMapping("/get/{sceneId}/{logId}/{appName}/**")
    public ResponseEntity<String> getMockRespGet(@PathVariable String appName,
                                                 @PathVariable Long sceneId,
                                                 @PathVariable Long  logId,
                                                 HttpServletRequest request) {
        return mockConfigService.getMockRespPostOrPut(appName, sceneId, logId, null, request, MethodEnum.GET.getMethod());
    }

    /**
     * 处理PUT请求的Mock响应
     * @param appName 应用名称
     * @param sceneId 场景ID
     * @param reqBody 请求体内容
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @PutMapping("/get/{sceneId}/{logId}/{appName}/**")
    public ResponseEntity<String> getMockRespPut(@PathVariable String appName,
                                                 @PathVariable Long sceneId,
                                                 @PathVariable Long  logId,
                                                 @RequestBody(required = false) String reqBody,
                                                 HttpServletRequest request) {
        return mockConfigService.getMockRespPostOrPut(appName, sceneId, logId, reqBody, request, MethodEnum.PUT.getMethod());
    }

    /**
     * 处理DELETE请求的Mock响应
     * @param appName 应用名称
     * @param sceneId 场景ID
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @DeleteMapping("/get/{sceneId}/{logId}/{appName}/**")
    public ResponseEntity<String> getMockRespDelete(@PathVariable String appName,
                                                    @PathVariable Long sceneId,
                                                    @PathVariable Long  logId,
                                                    HttpServletRequest request) {
        return mockConfigService.getMockRespPostOrPut(appName, sceneId, logId, null, request, MethodEnum.DELETE.getMethod());
    }

    /**
     * 获取标准Mock信息
     * @param req mockRequest数据
     * @return 返回接口地址
     */
    @PostMapping("/match/build/url")
    public String matchBuildUrl(@RequestBody String req) {
        return mockConfigService.matchBuildUrl(req);
    }

    @PostMapping("/build/mock/resp")
    public String buildStandardMockResp(@RequestBody String req) throws InterruptedException {
        return mockConfigService.buildStandardMockResp(req);
    }

    @GetMapping("/get/gray/scale/apps")
    public String getGrayScaleApps() {
        return mockConfigService.getProdAppWhiteList();
    }

}
