package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.htestauto.common.req.mock.MockRequest;
import cn.caijiajia.htestauto.comp.HTestAutoComp;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.domain.MockHeaderMapResp;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.utils.HttpUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.*;

import static cn.caijiajia.htestauto.service.parse.VariableParse.MOCK_SCENE_REQ_REDIS_KEY_FORMAT;

/**
 * Mock网关服务
 * <p>
 * 主要职责：
 * <ul>
 *   <li>构建标准Mock场景响应</li>
 *   <li>处理灰度应用的Mock请求</li>
 *   <li>管理Mock配置和响应</li>
 * </ul>
 * <p>
 * 该服务作为Mock请求的统一入口，负责Mock请求的校验、环境判断、分发处理等。
 */
@Service
@Slf4j
public class MockGatWayService {

    /**
     * 错误信息前缀
     */
    private static final String ERROR_MESSAGE_PREFIX = "[HTestMock]";

    /**
     * 标准Mock响应接口路径
     */
    private static final String MOCK_INFO_PATH = "/standard/mock/config/build/mock/resp";

    @Resource
    private AppInfo appInfo;

    @Resource
    private MockConfigService mockConfigService;

    @Resource
    private HTestAutoComp hTestAutoComp;

    @Resource
    private RedisUtils redisUtils;

    /**
     * 构建标准Mock场景响应
     * <p>
     * 1. 构建Mock请求对象
     * 2. 校验Mock环境
     * 3. 根据是否为灰度应用分发处理
     *
     * @param appName 应用名称
     * @param reqBody 请求体
     * @param request HTTP请求对象
     * @param method  请求方法
     * @return ResponseEntity 包含Mock响应的ResponseEntity对象
     * @throws IOException           当IO操作失败时抛出
     * @throws InterruptedException  线程中断时抛出
     * @throws HTestAutoException    当Mock请求构建失败或环境不支持Mock时抛出
     */
    public ResponseEntity<String> buildStandardMockSceneResp(String appName, String reqBody,
            HttpServletRequest request, String method) throws IOException, InterruptedException {
        // 1. 构建Mock请求对象
        MockRequest mockRequest = buildAndValidateMockRequest(request, appName, reqBody, method);
        //redisUtils.setCaseParamValue(String.format(MOCK_SCENE_REQ_REDIS_KEY_FORMAT, sceneId), mockRequest);
        log.info("构建直接调用HTestMock请求对象, {}", mockRequest);
        // 2. 环境检查
        validateMockEnvironment(mockRequest);

        // 3. 处理灰度应用或标准应用
        return handleGrayScaleMock(mockRequest);
    }

    /**
     * 构建并验证Mock请求
     * <p>
     * 通过HttpUtils工具类构建MockRequest对象，并校验其有效性。
     *
     * @param request HTTP请求对象
     * @param appName 应用名称
     * @param reqBody 请求体
     * @param method  请求方法
     * @return MockRequest 构建的Mock请求对象
     * @throws IOException        IO异常
     * @throws HTestAutoException 构建失败时抛出
     */
    private MockRequest buildAndValidateMockRequest(HttpServletRequest request, String appName, String reqBody, String method) throws IOException {
        MockRequest mockRequest = HttpUtils.buildMockRequest(request, appName, appInfo.getEnv().name(), reqBody, method);
        if (mockRequest == null) {
            throw new HTestAutoException(ERROR_MESSAGE_PREFIX + " build MockRequest failed.");
        }
        return mockRequest;
    }

    /**
     * 校验Mock环境是否允许Mock
     * <p>
     * 若当前环境不支持Mock，则抛出异常。
     *
     * @param mockRequest Mock请求对象
     * @throws HTestAutoException 当环境不支持Mock时抛出
     */
    private void validateMockEnvironment(MockRequest mockRequest) {
        if (mockConfigService.shouldSkipMock(mockRequest)) {
            throw new HTestAutoException(ERROR_MESSAGE_PREFIX + " 当前环境不支持Mock");
        }
    }

    /**
     * 处理灰度应用或标准应用的Mock请求
     * <p>
     * 根据Mock请求的context是否在灰度应用列表中，分发到不同的处理逻辑。
     *
     * @param mockRequest Mock请求对象
     * @return ResponseEntity 包含Mock响应的ResponseEntity对象
     * @throws InterruptedException 线程中断时抛出
     */
    private ResponseEntity<String> handleGrayScaleMock(MockRequest mockRequest) throws InterruptedException {
        Map<String, List<String>> grayScaleApps = mockConfigService.getGrayScaleApps();
        if (grayScaleApps.get(mockRequest.getContext()) != null) {
            log.info("处理灰度应用Mock请求: {}", mockRequest.getContext());
            String result = processGrayScaleMock(mockRequest);
            if (StringUtils.isEmpty(result)) {
                // 返回空响应时，建议调用方处理，避免NPE
                log.warn("灰度Mock响应为空，context: {}", mockRequest.getContext());
                return ResponseEntity.status(500).body("灰度Mock响应为空");
            }
            MockHeaderMapResp mockResp = JSON.parseObject(result, MockHeaderMapResp.class);
            return new ResponseEntity<>(mockResp.getReplyMsg(), mockConfigService.convertHeaderToMultiValueMap(mockResp.getHeader()), mockResp.getStatusCode());
        } else {
            log.info("处理标准应用Mock请求: {}", mockRequest.getContext());
            MockHeaderMapResp mockResp = processStandardMock(mockRequest);
            return new ResponseEntity<>(mockResp.getReplyMsg(), mockConfigService.convertHeaderToMultiValueMap(mockResp.getHeader()), mockResp.getStatusCode());
        }
    }

    /**
     * 处理灰度应用的Mock请求
     * <p>
     * 通过httpPost调用标准Mock响应接口，获取Mock响应内容。
     *
     * @param mockRequest Mock请求对象
     * @return String Mock响应内容，若异常或无响应返回null
     */
    private String processGrayScaleMock(MockRequest mockRequest) {
        try {
            String result = hTestAutoComp.httpPost(MOCK_INFO_PATH, JSONObject.toJSONString(mockRequest), null);
            if (StringUtils.isEmpty(result)) {
                log.warn("Mock返回空响应，请求上下文: {}", mockRequest.getContext());
                return null;
            }
            log.info("成功获取Mock响应，请求上下文: {}", mockRequest.getContext());
            return result;
        } catch (Exception e) {
            log.error("{} 调用接口异常，被调用应用: {}, 异常信息: {}", ERROR_MESSAGE_PREFIX, mockRequest.getContext(), e.getMessage(), e);
            return null;
        }
    }

    /**
     * 处理标准应用的Mock请求
     * <p>
     * 直接调用MockConfigService的processStandardMock方法。
     *
     * @param mockRequest Mock请求对象
     * @return MockHeaderMapResp Mock响应对象
     * @throws InterruptedException 线程中断时抛出
     */
    private MockHeaderMapResp processStandardMock(MockRequest mockRequest) throws InterruptedException {
        return mockConfigService.processStandardMock(mockRequest);
    }
}

