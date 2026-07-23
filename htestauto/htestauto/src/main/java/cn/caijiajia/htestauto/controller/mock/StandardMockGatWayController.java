package cn.caijiajia.htestauto.controller.mock;


import cn.caijiajia.htestauto.enums.MethodEnum;
import cn.caijiajia.htestauto.service.mock.MockGatWayService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 标准Mock配置控制器
 * 提供Mock URL构建、灰度配置以及Mock响应获取等功能
 * 出口网关直接调用使用
 */
@RestController
@RequestMapping("/mock")
public class StandardMockGatWayController {

    @Resource
    private MockGatWayService mockGatWayService;


    /**
     * 处理POST请求的Mock响应
     * @param appName 应用名称
     * @param reqBody 请求体内容
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @PostMapping("/{appName}/**")
    public ResponseEntity<String> getMockRespPost(@PathVariable String appName,
                                                  @RequestBody(required = false) String reqBody,
                                                  HttpServletRequest request) throws IOException, InterruptedException {
        return mockGatWayService.buildStandardMockSceneResp(appName, reqBody, request, MethodEnum.POST.getMethod());
    }

    /**
     * 处理GET请求的Mock响应
     * @param appName 应用名称
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @GetMapping("/{appName}/**")
    public ResponseEntity<String> getMockRespGet(@PathVariable String appName,
                                                 HttpServletRequest request) throws IOException, InterruptedException {
        return mockGatWayService.buildStandardMockSceneResp(appName, null, request, MethodEnum.GET.getMethod());
    }

    /**
     * 处理PUT请求的Mock响应
     * @param appName 应用名称
     * @param reqBody 请求体内容
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @PutMapping("/{appName}/**")
    public ResponseEntity<String> getMockRespPut(@PathVariable String appName,
                                                 @RequestBody(required = false) String reqBody,
                                                 HttpServletRequest request) throws IOException, InterruptedException {
        return mockGatWayService.buildStandardMockSceneResp(appName, reqBody, request, MethodEnum.PUT.getMethod());
    }

    /**
     * 处理DELETE请求的Mock响应
     * @param appName 应用名称
     * @param request HTTP请求对象
     * @return Mock响应结果
     */
    @DeleteMapping("/{appName}/**")
    public ResponseEntity<String> getMockRespDelete(@PathVariable String appName,
                                                    HttpServletRequest request) throws IOException, InterruptedException {
        return mockGatWayService.buildStandardMockSceneResp(appName, null, request, MethodEnum.DELETE.getMethod());
    }
}
