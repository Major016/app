package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.resp.StandardMockRuleResp;
import cn.caijiajia.htestauto.domain.MockChangeLog;
import cn.caijiajia.htestauto.domain.StandardMockRule;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import cn.caijiajia.htestauto.dto.enums.CommonSwitchEnum;
import cn.caijiajia.htestauto.dto.enums.MockChangeTypeEnum;
import cn.caijiajia.htestauto.dto.enums.SwitchEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.MockChangeLogMapper;
import cn.caijiajia.htestauto.mapper.StandardMockRuleMapper;
import cn.caijiajia.htestauto.mapper.StandardMockSceneMapper;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableList;
import com.ql.util.express.DefaultContext;
import com.ql.util.express.ExpressRunner;
import com.ql.util.express.IExpressContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StandardMockRuleService {

    @Resource
    private StandardMockRuleMapper standardMockRuleMapper;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    @Resource
    private MockChangeLogService mockChangeLogService;

    private final List<String> intExpress = ImmutableList.of(">", ">=", "<", "<=");

    public StandardMockRuleResp getStandardMockRuleDetail(Long id) {
        if (Objects.isNull(id)) {
            throw new RuntimeException("ID不能为空！");
        }
        List<StandardMockRule> allRules = this.getStandardMockRuleList(id, "");
        if (CollectionUtils.isEmpty(allRules)) {
            // 构造一个虚拟根节点返回，方便统一处理
            StandardMockRuleResp rootResp = new StandardMockRuleResp();
            rootResp.setId(null); // 虚拟根节点ID
            rootResp.setUuid("");
            rootResp.setConjunction("and"); // 虚拟根节点，默认为AND
            rootResp.setSort(1);
            rootResp.setChildren(null);
            return rootResp;
        }

        // 按 parentId 分组
        Map<String, List<StandardMockRule>> parentMap = allRules.stream()
                .collect(Collectors.groupingBy(p -> Optional.ofNullable(p.getParentId()).orElse("")));

        // 找到 root
        StandardMockRule rootPo = allRules.stream()
                .filter(p -> StringUtils.isEmpty(p.getParentId()))
                .findFirst()
                .orElseThrow(() -> new HTestAutoException("未找到根规则，ID：" + id));

        // 从 root 开始递归构建
        return buildTree(rootPo, parentMap);
    }

    /**
     * 递归：把一个 PO 和它的所有子节点，组装成 Resp 树
     */
    private StandardMockRuleResp buildTree(StandardMockRule po,
                                           Map<String, List<StandardMockRule>> parentMap) {
        StandardMockRuleResp resp = new StandardMockRuleResp();
        BeanUtils.copyProperties(po, resp);
        resp.setId(po.getUuid());

        // 取子节点列表，并按 sort 排序
        List<StandardMockRule> children = parentMap
                .getOrDefault(po.getUuid(), Collections.emptyList());
        children.sort(Comparator.comparingInt(StandardMockRule::getSort));

        // 递归组装
        List<StandardMockRuleResp> childResps = children.stream()
                .map(childPo -> buildTree(childPo, parentMap))
                .collect(Collectors.toList());
        resp.setChildren(CollectionUtils.isEmpty(childResps) ? null : childResps);
        return resp;
    }

    @Transactional
    public String saveOrUpdateStandardMockRule(Long id, StandardMockRuleResp req) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("规则ID不能为空！");
        }
        if (Objects.isNull(req)) {
            throw new HTestAutoException("请求参数不能为空！");
        }

        //before-更新前查询规则数据
        StandardMockRuleResp mockRuleDetailBefore = this.getStandardMockRuleDetail(id);

        // 进来的req里面， id为uuid， uuid为id
        List<StandardMockRule> allDbRules = this.getStandardMockRuleList(id, "");

        Set<Long> dbRuleIds = allDbRules.stream()
                .map(StandardMockRule::getId)
                .collect(Collectors.toSet());

        log.info("数据库规则ID列表: {}", dbRuleIds);
        Set<Long> reqRuleIds = new HashSet<>();
        // 递归处理规则树，parentId 为空字符串代表顶层
        String expression = saveOrUpdateRecursive(id,"", reqRuleIds, req);
        // 更新mock_scene 表
        checkRuleTemplate(id, expression);
        this.saveOrUpdateSceneRuleTemplate(id, expression);

        log.info("拼成的表达式为: {}", expression);
        // 删除多余的规则
        log.info("请求规则ID列表: {}", reqRuleIds);
        dbRuleIds.removeAll(reqRuleIds);
        if (CollectionUtils.isNotEmpty(dbRuleIds)) {
            standardMockRuleMapper.deleteByPrimaryKeys(dbRuleIds);
        }

        //after-更新前查询规则数据
        StandardMockRuleResp mockRuleDetailAfter = this.getStandardMockRuleDetail(id);
        //新增change_log记录
        mockChangeLogService.saveMockChangeLog(id, MockChangeTypeEnum.RULE.name(),
                mockRuleDetailBefore==null?null:JSON.toJSONString(mockRuleDetailBefore), JSON.toJSONString(req));

        return String.valueOf(id);
    }


    private void checkRuleTemplate(Long sceneId, String expression) {
        Condition<StandardMockScene> condition = new Condition<>(StandardMockScene.class);
        condition.and().andEqual(StandardMockScene::getId, sceneId);
        StandardMockScene currentStandardMockScene = standardMockSceneMapper.findOne(condition);
        Condition<StandardMockScene> condition1 = new Condition<>(StandardMockScene.class);
        condition1.and().andEqual(StandardMockScene::getInterfaceId, currentStandardMockScene.getInterfaceId());
        condition1.and().andEqual(StandardMockScene::getSwitchFlag, CommonSwitchEnum.YES.getCode());
        List<StandardMockScene> standardMockScenes = standardMockSceneMapper.findAllByCondition(condition1);
        if (CollectionUtils.isNotEmpty(standardMockScenes)) {
            List<StandardMockScene> ruleTemplateIsEmpty = standardMockScenes.stream().filter(standardMockScene -> StringUtils.isEmpty(standardMockScene.getRuleTemplate())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(ruleTemplateIsEmpty) && StringUtils.isEmpty(expression)) {
                throw new HTestAutoException("已经存在无策略的场景！场景名称：" + ruleTemplateIsEmpty.get(0).getScene());
            }
        }
    }

    private void saveOrUpdateSceneRuleTemplate(Long sceneId, String expression) {
        Condition<StandardMockScene> condition = new Condition<>(StandardMockScene.class);
        condition.and().andEqual(StandardMockScene::getId, sceneId);

        StandardMockScene respDb = standardMockSceneMapper.findOne(condition);
        if (Objects.isNull(respDb)) {
            throw new HTestAutoException("场景不存在！");
        } else {
            respDb.setRuleTemplate(expression);
            respDb.setUpdatedAt(null);
            respDb.setUpdatedBy(ParameterThreadLocal.getName());
            standardMockSceneMapper.updateByPrimaryKey(respDb);
        }
    }

    private String saveOrUpdateRecursive(Long sceneId, String parentId, Set<Long> reqRuleIds, StandardMockRuleResp req) {
        //reqRuleIds初始为空集合, req为页面数据
        StandardMockRule po = new StandardMockRule();
        BeanUtils.copyProperties(req, po);
        po.setParentId(parentId);
        po.setSceneId(sceneId);
        // 其他字段（根据需要补充默认值）
        // StandardMockRule poDb = this.getStandardMockRule(sceneId, req.getId());
        this.checkRule(po);

        // 新增及修改，不会走到下面的逻辑
        if (StringUtils.isEmpty(req.getId())) {
            throw new HTestAutoException("无任何内容修改，不用重复提交！");
        }
        po.setId(null);
        po.setUuid(req.getId());
        po.setCreatedBy(ParameterThreadLocal.getName());
        po.setUpdatedBy(ParameterThreadLocal.getName());
        // 插入后拿到自增 ID
        standardMockRuleMapper.save(po); // insert 后会回填 ID（前提是 MyBatis 配置了 useGeneratedKeys）
        // 设置更新或者新增的NodeId
        if (Objects.nonNull(po.getId())) {
            reqRuleIds.add(po.getId());
        }

        // 递归处理子节点
        if (req.getChildren() != null && !req.getChildren().isEmpty()) {
            List<String> childExprList = new ArrayList<>();
            int sort = 0;
            for (StandardMockRuleResp child : req.getChildren()) {
                sort++;
                child.setSort(sort);
                String childExpr = saveOrUpdateRecursive(sceneId, po.getUuid(), reqRuleIds, child);
                if (StringUtils.isNotBlank(childExpr)) {
                    childExprList.add(childExpr);
                }
            }
            return "(" + String.join(" " + req.getConjunction() + " ", childExprList) + ")";
        } else {
            // 拼接叶子节点表达式
            if (StringUtils.isBlank(req.getFunction()) || StringUtils.isBlank(req.getOperation()) || StringUtils.isBlank(req.getValue())) {
                return "";
            }
            String stringValue = "";
            if (intExpress.contains(req.getOperation())) {
                stringValue = req.getValue();
            } else {
                stringValue = "\"" + req.getValue() + "\"";
            }

            // node.getFunctionParam()则去掉前面的,
            if (StringUtils.isNotEmpty(req.getFunctionParam())) {
                return req.getFunction() + "(" + req.getType() + "," + req.getFunctionParam() + ") " + req.getOperation() + " " + stringValue;
            } else {
                return req.getFunction() + "(" + req.getType() + ") " + req.getOperation() + " " + stringValue;
            }

        }
    }

    private void checkRule(StandardMockRule po) {
        if (StringUtils.isNotEmpty(po.getType()) && StringUtils.isNotEmpty(po.getFunction()) && !"not".equals(po.getFunction()) && StringUtils.isEmpty(po.getFunctionParam())) {
            throw new HTestAutoException("类型: " + po.getType() + ", 使用的函数入参不能为空！");
        }
        // req_path, get, 校验FunctionParam必须为int类型
        if (StringUtils.isNotEmpty(po.getType()) && "req_path".equals(po.getType()) && "get".equals(po.getFunction())) {
            try {
                Integer.parseInt(po.getFunctionParam());
            } catch (NumberFormatException e) {
                throw new HTestAutoException("类型: " + po.getType() + ", 使用的函数入参必须是int类型！");
            }
        }
    }

    public List<StandardMockRule> getStandardMockRuleList(Long sceneId, String parentId) {
        Condition<StandardMockRule> condition = new Condition<>(StandardMockRule.class);
        condition.and().andEqual(StandardMockRule::getSceneId, sceneId);
        if (StringUtils.isNotEmpty(parentId)) {
            condition.and().andEqual(StandardMockRule::getParentId, parentId);
        }
        return standardMockRuleMapper.findAllByCondition(condition);
    }

    public StandardMockRule getStandardMockRule(Long sceneId, String uuid) {
        Condition<StandardMockRule> condition = new Condition<>(StandardMockRule.class);
        if (Objects.nonNull(uuid)) {
            condition.and().andEqual(StandardMockRule::getId, uuid);
        }
        if (Objects.nonNull(sceneId)) {
            condition.and().andEqual(StandardMockRule::getSceneId, sceneId);
        }
        return standardMockRuleMapper.findOne(condition);
    }


    public List<StandardMockRule> getTenMinStandardMockRule(){

        //获取当前时间，秒为0
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        Condition<StandardMockRule> condition = new Condition<>(StandardMockRule.class);

        //15:20 [15:10:00-15:20:00)
        //15:30 [15:20:00-15:30:00)
        condition.and().andGreaterThanEqual(StandardMockRule::getUpdatedAt, now.minusMinutes(10));
        condition.and().andLessThan(StandardMockRule::getUpdatedAt, now);

        Hints<StandardMockRule> hints = new Hints<>();
        hints.addSort(StandardMockRule::getUpdatedAt, Direction.DESC);

        //当前时间十分钟内修改的规则
        return standardMockRuleMapper.findAllByConditionHints(condition,hints);

    }


    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime now_10 = now.minusMinutes(10);
        LocalDateTime now1 = LocalDateTime.now().withSecond(0);
        LocalDateTime now1_10=now1.minusMinutes(10);
        System.out.println(now);
        System.out.println(now_10);
        System.out.println(now1);
        System.out.println(now1_10);

    }

}
