package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.htestauto.common.req.mock.MockRequest;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import cn.caijiajia.htestauto.utils.ExpressionParser;
import cn.caijiajia.htestauto.utils.QLExpressEvaluator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MockExpressionService {

    /**
     * 评估Mock场景规则
     * @param mockScenes Mock场景列表
     * @param mockRequest Mock请求对象
     * @return 是否命中规则
     */
    public Long evaluateMockScenes(List<StandardMockScene> mockScenes, MockRequest mockRequest, String processedPath) {
        if (CollectionUtils.isEmpty(mockScenes)) {
            return null;
        }
        log.info("mockScenes处理前为: {}", mockScenes);

        // 按照规则模板存在性和优先级排序
        //        mockScenes.sort((scene1, scene2) -> {
        //            boolean hasRule1 = StringUtils.isNotEmpty(scene1.getRuleTemplate());
        //            boolean hasRule2 = StringUtils.isNotEmpty(scene2.getRuleTemplate());
        //
        //            // 首先按照规则模板存在性排序
        //            if (hasRule1 != hasRule2) {
        //                return hasRule1 ? -1 : 1;
        //            }
        //
        //            // 然后按照优先级排序（升序）
        //            return scene1.getPriority().compareTo(scene2.getPriority());
        //        });
        // 按照优先级排序（升序）
        mockScenes.sort(Comparator.comparing(StandardMockScene::getPriority));
        log.info("mockScenes处理后为: {}", mockScenes);

        List<StandardMockScene> scenesWithRules = mockScenes.stream()
                .filter(scene -> StringUtils.isNotEmpty(scene.getRuleTemplate()))
                .collect(Collectors.toList());

        // 所有规则表达式为空，则返回需要Mock
        if (CollectionUtils.isEmpty(scenesWithRules)) {
            return mockScenes.get(0).getId();
        }

        for (StandardMockScene mockScene : mockScenes) {
            if (StringUtils.isEmpty(mockScene.getRuleTemplate())) {
                log.info("[htestmock] 命中无规则配置的接口");
                return mockScene.getId();
            }

            try {
                String script = ExpressionParser.preprocess(mockScene.getRuleTemplate(), mockRequest, processedPath);
                log.info("[htestmock] 命中Mock规则 - 脚本: {}", script);
                if(QLExpressEvaluator.evaluate(script)) {
                    return mockScene.getId();
                }
            } catch (Exception e) {
                log.error("[htestmock] 规则表达式执行失败: {}", mockScene.getRuleTemplate(), e);
            }
        }

        return null;
    }
}