package cn.caijiajia.htestauto.service.mock;


import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.feign.utils.UrlUtil;
import cn.caijiajia.framework.global.AppInfo;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.mock.MockRequest;
import cn.caijiajia.htestauto.common.req.mock.MockRespInfoReq;
import cn.caijiajia.htestauto.common.req.mock.MockRespRequest;
import cn.caijiajia.htestauto.common.resp.MockGrayScaleConfig;
import cn.caijiajia.htestauto.common.resp.StandardMockGrayScaleConfig;
import cn.caijiajia.htestauto.comp.HTestAutoComp;
import cn.caijiajia.htestauto.comp.RedisUtils;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.MockReqSourceEnum;
import cn.caijiajia.htestauto.enums.MockGrayScaleTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.StandardMockGrayScaleConfigMapper;
import cn.caijiajia.htestauto.mapper.StandardMockReplyLogMapper;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.caijiajia.htestauto.service.parse.VariableParse.MOCK_SCENE_REQ_REDIS_KEY_FORMAT;

/**
 * Mock URL构建服务
 * 提供Mock URL的构建、匹配和响应处理等功能
 */
@Service
@Slf4j
public class MockConfigService {

    private static final String APP_WHITE_LIST_PATH = "/web/application/white/list/";

    private static final String MOCK_GRAY_SCALE_CONFIG_CACHE_KEY = "mock_gray_scale_config";

    @Resource
    private StandardMockRuleRespService mockRuleRespService;

    @Resource
    private StandardMockGrayScaleConfigMapper mockGrayScaleConfigMapper;

    @Resource
    private MockExpressionService mockExpressionService;

    @Resource
    private StandardMockReplyLogMapper standardMockReplyLogMapper;

    @Resource
    private HTestAutoComp hTestAutoComp;

    @Resource
    private AppInfo appInfo;
    @Autowired
    private StandardMockRuleRespService standardMockRuleRespService;

    @Resource
    private RedisUtils redisUtils;

    /**
     * Redis中存放Mock灰度配置的key，带环境隔离
     */
    private String getMockGrayScaleRedisKey() {
        try {
            String env = appInfo != null && appInfo.getEnv() != null ? String.valueOf(appInfo.getEnv()).toLowerCase() : "unknown";
            return MOCK_GRAY_SCALE_CONFIG_CACHE_KEY + ":" + env;
        } catch (Exception e) {
            return MOCK_GRAY_SCALE_CONFIG_CACHE_KEY + ":unknown";
        }
    }

    private String getHTestAutoServiceUrl(String env) {
        switch (env) {
            case "local":
                return "http://192.168.113.114:8084/htestauto";
            case "dev":
                return "http://htestauto.apps01.ali-bj-dev03.shuheo.net/htestauto";
            case "sit":
                return "http://htestauto.apps01.ali-bj-sit03.shuheo.net/htestauto";
            default:
                return null;
        }
    }

    public MockGrayScaleConfig getMockGrayScaleConfigV2() {
        String mockGrayScaleConfigStr = redisUtils.getKeyValue(getMockGrayScaleRedisKey());
        if (StringUtils.isNotEmpty(mockGrayScaleConfigStr)) {
            return JSON.parseObject(mockGrayScaleConfigStr, MockGrayScaleConfig.class);
        }
        return this.getMockGrayScaleConfig();
    }

    /**
     * 获取Mock灰度配置信息
     * 添加缓存优化，避免频繁查询数据库
     *
     * @return Mock灰度配置对象
     */
    public MockGrayScaleConfig getMockGrayScaleConfig() {

        List<StandardMockGrayScaleConfig> list = mockGrayScaleConfigMapper.findAll();
        MockGrayScaleConfig mockGrayScaleConfig = new MockGrayScaleConfig();

        if (Objects.isNull(list)) {
            try {
                // 即使为空也写入Redis，避免缓存穿透（不设置过期时间）
                redisUtils.setKeyValue(getMockGrayScaleRedisKey(), JSON.toJSONString(mockGrayScaleConfig));
            } catch (Exception e) {
                log.warn("[htestmock] 空灰度配置写入Redis失败", e);
            }
            log.info("[htestmock] 数据库查询结果为空，已缓存空配置");
            return mockGrayScaleConfig;
        }

        // 构建配置对象
        mockGrayScaleConfig.setAppWhiteList(
                list.stream()
                        .filter(item -> Objects.equals("app", item.getType()))
                        .map(StandardMockGrayScaleConfig::getName)
                        .collect(Collectors.toList())
        );
        mockGrayScaleConfig.setMockInterfaceBlackList(
                list.stream()
                        .filter(item -> Objects.equals("api", item.getType()))
                        .collect(Collectors.toList())
        );

        mockGrayScaleConfig.setMockAppBlackListV2(list.stream()
                .filter(item -> Objects.equals("b_app", item.getType()))
                .map(StandardMockGrayScaleConfig::getName)
                .collect(Collectors.toList()));

        // 策略调整
        String mockWhiteListV2 = this.getProdAppWhiteList();
        if (StringUtils.isNotEmpty(mockWhiteListV2)) {
            Map<String, List<String>> mockWhiteListV2Map = JSON.parseObject(mockWhiteListV2, new TypeReference<Map<String, List<String>>>() {});
            mockGrayScaleConfig.setMockWhiteListV2(mockWhiteListV2Map);
        }
        // mockGrayScaleConfig.setMockAppBlackListV2(ImmutableList.of("mockservice", "feeclearingfirst"));

        // 写入 Redis（不设置过期时间）
        try {
            redisUtils.setKeyValue(getMockGrayScaleRedisKey(), JSON.toJSONString(mockGrayScaleConfig));
        } catch (Exception e) {
            log.warn("[htestmock] 灰度配置写入Redis失败", e);
        }

        return mockGrayScaleConfig;
    }


    public String getProdAppWhiteList() {
        if (Env.dev.equals(appInfo.getEnv()) || Env.sit.equals(appInfo.getEnv() )) {
            try {
                String result = hTestAutoComp.requestProdGet(APP_WHITE_LIST_PATH + "sit",  null);
                if (StringUtils.isEmpty(result)) {
                    return null;
                }
                return result;
            } catch (Exception e) {
                return null;
            }
        } else {
            return null;
        }
    }


    /**
     * 清除Mock灰度配置缓存
     * 当配置发生变化时调用此方法刷新缓存
     */
    public void clearMockGrayScaleConfigCache() {
        log.info("[htestmock] 准备清除Mock灰度配置缓存");
        try {
            redisUtils.deleteKey(getMockGrayScaleRedisKey());
            log.info("[htestmock] Redis中Mock灰度配置已清除, key:{}", getMockGrayScaleRedisKey());
        } catch (Exception e) {
            log.warn("[htestmock] 清理Redis灰度配置失败", e);
        }
    }

    /**
     * 构建Mock URL
     * 核心逻辑：
     * 1. 解析请求参数为MockRequest对象
     * 2. 根据context进行路由判断（特殊context直接返回原URL）
     * 3. 动态加载mock配置（按需刷新）
     * 4. 匹配接口配置和规则表达式
     * 5. 命中规则则返回Mock服务URL，否则返回原URL
     *
     * @param req 包含URL、参数等信息的JSON字符串
     * @return 命中Mock规则时返回Mock服务URL，否则返回原始URL
     */
    public String buildMockUrl(String req) {
        // 1. 参数解析和初始化
        MockRequest mockRequest = parseMockRequest(req);
        if (mockRequest == null) {
            return req;
        }

        // 2. 环境检查
        if (shouldSkipMock(mockRequest)) {
            return mockRequest.getUrl();
        }

        // 3. 灰度应用检查
        Map<String, List<String>> grayScaleApps = this.getGrayScaleApps();

        if (grayScaleApps.get(mockRequest.getContext()) != null) {
            return handleGrayScaleAppRequest(mockRequest, req);
        }

        return processMockUrl(mockRequest, MockReqSourceEnum.FEIGN.getType());
    }

    /**
     * 解析Mock请求参数
     *
     * @param req 请求JSON字符串
     * @return MockRequest对象，解析失败返回null
     */
    private MockRequest parseMockRequest(String req) {
        try {
            return JSONObject.parseObject(req, MockRequest.class);
        } catch (Exception e) {
            log.error("[htestmock] 解析请求参数失败: {}", req, e);
            return null;
        }
    }

    /**
     * 检查是否需要跳过Mock处理
     *
     * @param mockRequest Mock请求对象
     * @return true表示需要跳过，false表示需要继续处理
     */
    public boolean shouldSkipMock(MockRequest mockRequest) {
        // 生产环境不处理
        if (Env.prod.equals(appInfo.getEnv())) {
            return true;
        }

        // 特殊context直接放行
        String context = mockRequest.getContext();
        if ("mockservice".equalsIgnoreCase(context) || StringUtils.isEmpty(context)) {
            log.info("[htestmock]context:{}不走Mock，直接返回原始URL", context);
            return true;
        }

        return false;
    }

    /**
     * 获取灰度应用列表
     *
     * @return 灰度应用名称列表
     */
    public Map<String, List<String>> getGrayScaleApps() {
        try {
            // 仅从 Redis 获取配置
            String redisVal = redisUtils.getKeyValue(getMockGrayScaleRedisKey());
            MockGrayScaleConfig cachedConfig = StringUtils.isNotBlank(redisVal)
                    ? JSON.parseObject(redisVal, MockGrayScaleConfig.class)
                    : null;

            if (cachedConfig == null) {
                log.warn("灰度配置Redis缓存为空，尝试从数据库刷新");
                this.getMockGrayScaleConfig();
                redisVal = redisUtils.getKeyValue(getMockGrayScaleRedisKey());
                cachedConfig = StringUtils.isNotBlank(redisVal)
                        ? JSON.parseObject(redisVal, MockGrayScaleConfig.class)
                        : null;
                if (cachedConfig == null) {
                    log.error("灰度配置刷新后仍为空");
                    return Collections.emptyMap();
                }
            }

            // 获取白名单配置
            Map<String, List<String>> whiteListV2 = cachedConfig.getMockWhiteListV2();

            // 4. 返回不可变Map，避免外部修改
            return whiteListV2 != null ? Collections.unmodifiableMap(whiteListV2) : Collections.emptyMap();

        } catch (Exception e) {
            log.error("获取灰度应用配置异常", e);
            return Collections.emptyMap();
        }
    }

    /**
     * 处理灰度应用请求
     *
     * @param mockRequest Mock请求对象
     * @param req         原始请求JSON
     * @return Mock URL或原始URL
     */
    private String handleGrayScaleAppRequest(MockRequest mockRequest, String req) {
        try {
            String MOCK_INFO_PATH = "/standard/mock/config/match/build/url";
            String result = hTestAutoComp.httpPost(MOCK_INFO_PATH, req, null);
            if (StringUtils.isEmpty(result)) {
                log.info("[htestmock]: 去获取/match/build/url异常，返回结果为空，被调用应用: {}",
                        mockRequest.getContext());
                return mockRequest.getUrl();
            }

            log.info("[htestmock]被调用应用{}: 去获取/match/build/url数据为: {}",
                    mockRequest.getContext(), result);
            return result;
        } catch (Exception e) {
            log.error("[htestmock] 调用接口异常，被调用应用: {}, 异常信息: {}",
                    mockRequest.getContext(), e.getMessage(), e);
            return mockRequest.getUrl();
        }
    }

    /**
     * 处理Mock URL构建
     *
     * @param mockRequest Mock请求对象
     * @return Mock URL或原始URL
     */
    private String processMockUrl(MockRequest mockRequest, String sourceType) {
        // 1. 获取应用配置
        StandardMockApplication mockApp = mockRuleRespService
                .getStandardMockApplication(mockRequest.getContext(), "local".equals(mockRequest.getEnv()) ? "dev" : mockRequest.getEnv());
        if (!isValidMockApp(mockApp, mockRequest)) {
            return mockRequest.getUrl();
        }

        // 2. 获取接口配置
        List<StandardMockInterface> interfaces = mockRuleRespService
                .getStandardMockInterfaces(mockApp.getId());
        if (!isValidMockInterface(interfaces, mockRequest)) {
            return mockRequest.getUrl();
        }

        // 3. 获取场景配置
        List<Long> interfaceIds = interfaces.stream()
                .map(StandardMockInterface::getId)
                .collect(Collectors.toList());
        List<StandardMockScene> scenes = mockRuleRespService
                .getStandardMockScenes(interfaceIds);
        if (CollectionUtils.isEmpty(scenes)) {
            return mockRequest.getUrl();
        }

        // 4. 处理URL并匹配规则
        String processedPath = processUrl(mockRequest, sourceType);
        return matchMockRules(interfaces, scenes, mockRequest, processedPath);
    }

    /**
     * 验证Mock应用配置
     *
     * @param mockApp     Mock应用配置
     * @param mockRequest Mock请求对象
     * @return true表示有效，false表示无效
     */
    private boolean isValidMockApp(StandardMockApplication mockApp, MockRequest mockRequest) {
        if (mockApp == null || mockApp.getAppName() == null ||
                !mockApp.getAppName().equals(mockRequest.getContext())) {
            log.info("[htestmock]应用:{}不存在Mock应用，直接返回原始URL", mockRequest.getContext());
            return false;
        }
        return true;
    }

    /**
     * 验证Mock接口配置
     *
     * @param interfaces  Mock接口配置列表
     * @param mockRequest Mock请求对象
     * @return true表示有效，false表示无效
     */
    private boolean isValidMockInterface(List<StandardMockInterface> interfaces, MockRequest mockRequest) {
        if (CollectionUtils.isEmpty(interfaces)) {
            log.info("[htestmock] 应用:{}未配置Mock接口，直接返回原始URL", mockRequest.getContext());
            return false;
        }
        return true;
    }

    /**
     * 处理URL路径
     *
     * @param mockRequest Mock请求对象
     * @return 处理后的URL路径
     */
    private String processUrl(MockRequest mockRequest, String sourceType) {
        String uriExcludeSchemaAndHost = UrlUtil.getUriExcludeSchemaAndHost(mockRequest.getUrl());
        String cleanUriExcludeSchemaAndHost = UrlUtil.getUriExcludeSchemaAndHost(mockRequest.getClearUrl());
        String newPath = cleanUriExcludeSchemaAndHost.replaceFirst(MockReqSourceEnum.FEIGN.getType().equals(sourceType) ? mockRequest.getContext() : "htestauto/mock/" + mockRequest.getContext(), "");
        log.info("[htestmock] 路径处理结果 - 原始路径:{}, 清洗后路径:{}, 替换后路径:{}",
                uriExcludeSchemaAndHost, cleanUriExcludeSchemaAndHost, newPath);
        return newPath;
    }

    /**
     * 匹配Mock规则并构建URL
     *
     * @param interfaces    Mock接口配置列表
     * @param scenes        Mock场景配置列表
     * @param mockRequest   Mock请求对象
     * @param processedPath 处理后的URL路径
     * @return Mock URL或原始URL
     */
    private String matchMockRules(List<StandardMockInterface> interfaces,
                                  List<StandardMockScene> scenes,
                                  MockRequest mockRequest,
                                  String processedPath) {
        Map<Long, List<StandardMockScene>> scenesByInterfaceId = scenes.stream()
                .collect(Collectors.groupingBy(StandardMockScene::getInterfaceId));

        for (StandardMockInterface mockInterface : interfaces) {
            if (isMatchingInterface(mockInterface, mockRequest, processedPath)) {
                List<StandardMockScene> interfaceScenes = scenesByInterfaceId.get(mockInterface.getId());
                if (interfaceScenes == null) {
                    return mockRequest.getUrl();
                }

                Long sceneId = mockExpressionService.evaluateMockScenes(interfaceScenes, mockRequest, processedPath);
                Long logId = addMockReplyLog(mockInterface, mockRequest, sceneId);
                if (logId == null) {
                    logId = 1L; // 默认日志ID
                }

                if (sceneId != null) {
                    return buildMockServiceUrl(mockRequest, sceneId, logId);
                }
            }
        }
        return mockRequest.getUrl();
    }

    /**
     * 添加Mock响应日志
     *
     * @param mockInterface Mock接口配置
     * @param mockRequest   Mock请求对象
     * @param sceneId       场景ID
     * @return 日志ID
     */
    private Long addMockReplyLog(StandardMockInterface mockInterface,
                                 MockRequest mockRequest,
                                 Long sceneId) {
        StandardMockReplyLog log = new StandardMockReplyLog();
        log.setAppName(mockRequest.getAppName());
        log.setInterfaceId(mockInterface.getId());
        log.setReqLog(JSONObject.toJSONString(mockRequest));
        if (Objects.nonNull(sceneId)) {
            log.setSceneId(sceneId);
        }
        standardMockReplyLogMapper.save(log);
        return log.getId();
    }

    /**
     * 检查接口是否匹配
     *
     * @param mockInterface Mock接口配置
     * @param mockRequest   Mock请求对象
     * @param processedPath 处理后的URL路径
     * @return true表示匹配，false表示不匹配
     */
    private boolean isMatchingInterface(StandardMockInterface mockInterface,
                                        MockRequest mockRequest,
                                        String processedPath) {
        String uriExcludeSchemaAndHost = UrlUtil.getUriExcludeSchemaAndHost(mockInterface.getUrl());
        String mockInterfaceUrl = uriExcludeSchemaAndHost.replaceFirst(mockRequest.getContext(), "");
        String regexPattern = mockInterfaceUrl
                .replaceAll("\\{([^}]+)}", "([^/]+)")  // 将 {xxx} 转换为 ([^/]+)
                .replaceAll("/", "\\\\/");  // 转义斜杠
        return mockRequest.getMethod().equals(mockInterface.getMethod()) &&
                Pattern.compile(regexPattern).matcher(processedPath).matches();
    }

    /**
     * 构建Mock服务URL
     *
     * @param mockRequest 原始URL
     * @param sceneId     场景ID
     * @param logId       日志ID
     * @return Mock服务URL
     */
    private String buildMockServiceUrl(MockRequest mockRequest, Long sceneId, Long logId) {
        String uriExcludeSchemaAndHost = UrlUtil.getUriExcludeSchemaAndHost(mockRequest.getUrl());
        String mockUrl = getHTestAutoServiceUrl(mockRequest.getEnv()) +
                "/standard/mock/config/get/" + sceneId + "/" + logId +
                (uriExcludeSchemaAndHost.startsWith("/") ? "" : "/") +
                uriExcludeSchemaAndHost;
        log.info("[htestmock] 命中Mock规则 - 原始URL: {}, MockURL: {}", mockRequest.getUrl(), mockUrl);
        return mockUrl;
    }

    /**
     * 将Map转换为MultiValueMap
     *
     * @param headerMap 原始header Map
     * @return MultiValueMap格式的header
     */
    private MultiValueMap<String, String> convertToMultiValueMap(Map<String, String> headerMap) {
        MultiValueMap<String, String> multiValueMap = new LinkedMultiValueMap<>();
        if (headerMap != null) {
            headerMap.forEach(multiValueMap::add);
        }
        return multiValueMap;
    }

    /**
     * 将 JSON 字符串格式的 header 转换为 MultiValueMap
     *
     * @param headerJson header 的 JSON 字符串
     * @return MultiValueMap 格式的 header
     */
    public MultiValueMap<String, String> convertHeaderToMultiValueMap(String headerJson) {
        if (headerJson != null) {
            try {
                Map<String, String> parsedHeaderMap = JSON.parseObject(headerJson, new TypeReference<Map<String, String>>() {});
                if (parsedHeaderMap != null) {
                    MultiValueMap<String, String> responseHeaderMap = new LinkedMultiValueMap<>();
                    for (String key : parsedHeaderMap.keySet()) {
                        responseHeaderMap.add(key, parsedHeaderMap.get(key));
                    }
                    return responseHeaderMap;
                }
            } catch (Exception e) {
                log.error("[htestmock] 解析 header 失败: {}", headerJson, e);
            }
        }
        // 返回空
        return null;
    }

    public ResponseEntity<String> getMockRespPostOrPut(String appName, Long sceneId, Long logId, String reqBody, HttpServletRequest request, String method) {
        // 判断当前是否为灰度应用，灰度应用则去生产获取数据。
        if (StringUtils.isBlank(appName)) {
            log.error("应用名称不能为空");
            throw new HTestAutoException("应用名称不能为空");
        }
        if (request == null) {
            log.error("请求对象不能为空");
            throw new HTestAutoException("请求对象不能为空");
        }

        try {
            // 获取请求头信息
            Map<String, String> headerMap = getRequestHeaders(request);
            // 获取请求路径
            String path = request.getRequestURI();
            String newPath = extractMockPath(path, sceneId, logId, appName);
            // 获取请求参数
            Map<String, String[]> parameterMap = request.getParameterMap();

            // 根据业务需求处理mock响应
            MockRespRequest mockrespRequest = MockRespRequest.builder()
                    .context(appName)
                    .appName(appName)
                    .env(String.valueOf(appInfo.getEnv()))
                    .method(method)
                    .url(path)
                    .clearUrl(newPath)
                    .parameterMap(parameterMap)
                    .headers(headerMap)
                    .requestBody(reqBody)
                    .build();
            // 1.判断是否为灰度应用
            Map<String, List<String>> grayScaleApps = this.getGrayScaleApps();
            if (grayScaleApps.get(appName) != null) {
                // 如果在灰度应用列表中，则去生产上请求数据
                MockRespInfoReq postReqBody = MockRespInfoReq.builder()
                        .appName(appName)
                        .sceneId(sceneId)
                        .logId(logId)
                        .env(String.valueOf(appInfo.getEnv()))
                        .mockRespRequest(mockrespRequest)
                        .build();

                try {
                    String MOCK_INFO_PATH = "/standard/mock/resp/get/mock/resp/info";
                    log.info("FEIGN-postReqBody[MockRespInfoReq]: {}", JSON.toJSONString(postReqBody));
                    String result = hTestAutoComp.httpPost(MOCK_INFO_PATH, JSONObject.toJSONString(postReqBody), null);
                    if (StringUtils.isEmpty(result)) {
                        log.info("[htestmock]: 去获取应答，返回结果为空，被调用应用: {}", mockrespRequest.getContext());
                        return null;
                    } else {
                        log.info("[htestmock]被调用应用{}: 去获取应答数据为: {}", mockrespRequest.getContext(), result);
                        try {
                            MockHeaderMapResp mockResp = JSON.parseObject(result, MockHeaderMapResp.class);
                            return new ResponseEntity<>(mockResp.getReplyMsg(), convertHeaderToMultiValueMap(mockResp.getHeader()), mockResp.getStatusCode());
                        } catch (Exception e) {
                            log.error("[htestmock] JSON 解析异常，被调用应用: {}, 异常信息: {}", mockrespRequest.getContext(), e.getMessage(), e);
                            return null;
                        }
                    }
                } catch (Exception e) {
                    log.error("[htestmock] 调用接口异常，被调用应用: {}, 异常信息: {}", mockrespRequest.getContext(), e.getMessage(), e);
                    return null;
                }
            } else {
                // 调用当前环境数据
                log.info("[htestmock]应用: {}为非灰度应用，被调用应用: {}。在当前环境获取应答数据", mockrespRequest.getAppName(), mockrespRequest.getContext());
                MockHeaderMapResp mockResp = mockRuleRespService.getMockRespBySceneId(mockrespRequest.getContext(), sceneId, logId, String.valueOf(mockrespRequest.getEnv()), mockrespRequest, MockReqSourceEnum.FEIGN.getType());
                return new ResponseEntity<>(mockResp.getReplyMsg(), convertHeaderToMultiValueMap(mockResp.getHeader()), mockResp.getStatusCode());
            }
        } catch (Exception e) {
            log.error("初始化Mock响应失败, appName={}, error={}", appName, e.getMessage(), e);
            throw new HTestAutoException("初始化Mock响应失败: " + e.getMessage());
        }
    }

    public ResponseEntity<String> getMockRespGetOrDelete(String appName, Long sceneId, String reqBody, HttpServletRequest request, String method) {
        // 判断当前是否为灰度应用，灰度应用则去生产获取数据。
        log.info("getMockRespPost, appName={}, reqBody={}, method={}", appName, reqBody, method);
        return null;
    }

    /**
     * 获取请求头信息
     */
    private Map<String, String> getRequestHeaders(HttpServletRequest request) {
        Map<String, String> headerMap = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            String headerValue = request.getHeader(headerName);
            headerMap.put(headerName, headerValue);
        }
        return headerMap;
    }

    /**
     * 提取Mock路径
     */
    private String extractMockPath(String fullPath, Long sceneId, Long logId, String appName) {
        String mockPrefix = "htestauto/standard/mock/resp/get/" + sceneId + "/" + logId + "/" + appName;
        if (!fullPath.contains(mockPrefix)) {
            log.info("请求路径不包含mock前缀, path={}, appName={}", fullPath, appName);
            return fullPath;
        }
        String[] pathArr = fullPath.split(mockPrefix);
        return pathArr.length > 1 ? pathArr[1] : fullPath;
    }

    public String matchBuildUrl(String req) {
        long start = System.currentTimeMillis();
        MockRequest mockRequest = parseMockRequest(req);
        long end = System.currentTimeMillis();
        log.info("[mockStarter]: matchBuildUrl耗时:{}ms", end - start);
        if (mockRequest == null) {
            log.error("[htestmock] 请求解析失败, 请求: {}", req);
            return null;
        }
        return this.processMockUrl(mockRequest, MockReqSourceEnum.FEIGN.getType());
    }

    public MockHeaderMapResp processStandardMock(MockRequest mockRequest) throws InterruptedException {

        if (mockRequest == null) {
            return buildErrorResp("Mock入参数据为空", 500);
        }

        // 1. 获取Mock URL
        String mockUrl = this.processMockUrl(mockRequest, MockReqSourceEnum.GATEWAY.getType());
        String prefix = "/standard/mock/config";

        // 2. 判断mockUrl是否包含该路径
        if (mockUrl == null || !mockUrl.contains(prefix)) {
            return buildErrorResp("Mock未匹配到数据", 404);
        }

        // 3. 解析sceneId和logId
        Long[] ids = extractSceneAndLogId(mockUrl);
        if (ids == null) {
            log.warn("[processStandardMock] sceneId或logId为空, mockUrl={}", mockUrl);
            return buildErrorResp("sceneId或logId为空", 400);
        }
        Long sceneId = ids[0], logId = ids[1];

        // 4. 构造MockRespRequest，修复headers类型
        Map<String, String> singleValueHeaders = Optional.ofNullable(mockRequest.getHeaders())
                .map(map -> map.entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                e -> String.join(",", e.getValue())
                        )))
                .orElse(Collections.emptyMap());

        MockRespRequest mockrespRequest = MockRespRequest.builder()
                .context(mockRequest.getContext())
                .appName(mockRequest.getAppName())
                .env(String.valueOf(appInfo.getEnv()))
                .method(mockRequest.getMethod())
                .url(mockRequest.getUrl())
                .clearUrl(mockRequest.getClearUrl())
                .parameterMap(mockRequest.getParameterMap())
                .headers(singleValueHeaders)
                .requestBody(mockRequest.getRequestBody())
                .build();

        //场景响应来源于API时，会从redis中获取MockRequest的参数
        //redisUtils.setCaseParamValue(String.format(MOCK_SCENE_REQ_REDIS_KEY_FORMAT, sceneId), JSON.toJSONString(mockRequest));
        // 5. 获取Mock响应
        try {
            log.info("GATEWAY-postReqBody[MockRespInfoReq-MockRespRequest]: {}", JSON.toJSONString(mockrespRequest));
            return standardMockRuleRespService.getMockRespBySceneId(
                    mockRequest.getAppName(), sceneId, logId, mockRequest.getEnv(), mockrespRequest, MockReqSourceEnum.GATEWAY.getType());
        } catch (Exception e) {
            log.error("[processStandardMock] 获取Mock响应异常, appName={}, sceneId={}, logId={}",
                    mockRequest.getAppName(), sceneId, logId, e);
            return buildErrorResp("获取Mock响应异常", 500);
        }
    }

    /** 提取 sceneId 和 logId */
    private Long[] extractSceneAndLogId(String mockUrl) {
        try {
            String[] parts = mockUrl.split("/");
            for (int i = 0; i < parts.length; i++) {
                if ("get".equals(parts[i]) && i + 2 < parts.length) {
                    return new Long[]{Long.valueOf(parts[i + 1]), Long.valueOf(parts[i + 2])};
                }
            }
        } catch (Exception e) {
            log.error("[extractSceneAndLogId] 解析失败, mockUrl={}", mockUrl, e);
        }
        return null;
    }

    /** 构建错误响应 */
    private MockHeaderMapResp buildErrorResp(String msg, int status) {
        MockHeaderMapResp resp = new MockHeaderMapResp();
        resp.setReplyMsg(msg);
        resp.setStatusCode(standardMockRuleRespService.getHttpStatus(status));
        resp.setHeader("{\"content-type\": \"application/json;charset=UTF-8\"}");
        return resp;
    }

    public String buildStandardMockResp(String req) {
        if (StringUtils.isBlank(req)) {
            log.error("[buildStandardMockResp] 入参为空");
            return JSONObject.toJSONString(buildErrorResp("请求参数为空", 400));
        }
        try {
            MockRequest mockRequest = JSONObject.parseObject(req, MockRequest.class);
            if (mockRequest == null) {
                log.error("[buildStandardMockResp] 请求解析失败, req={}", req);
                return JSONObject.toJSONString(buildErrorResp("请求解析失败", 400));
            }
            MockHeaderMapResp mockResp = this.processStandardMock(mockRequest);
            return JSONObject.toJSONString(mockResp);
        } catch (Exception e) {
            log.error("[buildStandardMockResp] 处理异常, req={}, error={}", req, e.getMessage(), e);
            return JSONObject.toJSONString(buildErrorResp("系统异常: " + e.getMessage(), 500));
        }
    }
}

