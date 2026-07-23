package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.resp.EmployeeResp;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneDetail;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.DingTalkMsgTemplateEnum;
import cn.caijiajia.htestauto.dto.enums.SceneChangeActionEnum;
import cn.caijiajia.htestauto.enums.TaskTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.service.DingTalkService;
import cn.caijiajia.htestauto.service.InnerSsoCacheService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/6/4 17:44
 **/

@Service
@Slf4j
public class MockChangeNoticeService {

    @Resource
    private StandardMockSceneService standardMockSceneService;

    @Resource
    private StandardMockInterfaceService standardMockInterfaceService;

    @Resource
    private StandardMockApplicationService standardMockApplicationService;

    @Resource
    private DingTalkService dingTalkService;

    @Resource
    private InnerSsoCacheService innerSsoCacheService;

    @Resource
    private StandardMockRuleService standardMockRuleService;

    @Resource
    private StandardMockRuleRespService standardMockRuleRespService;


    /**
     MOCK平台场景变更通知
     --------------------------
     应用：
     环境：
     接口：
     场景：测试场景1
     变更动作：启用场景
     最近更新人（韩梅） 点击查看
      http://moka.dmz.sit.caijj.net/htestautoui/#/standard/mock/scene/detail/{applicationId}/{interfaceId}/{sceneId}?env={env}&appName={appname}
     http://moka.dmz.prod.caijj.net/htestautoui/#/standard/mock/scene/detail/19/26/36?env=sit&appName=htestauto

     如何处理 删除时，链接打不开

     */
    public void sendMockChangeNotice(Long sceneId, String action,String oldOwner,String updatedBy) {

        log.info("--Start--发送场景变更通知！sceneId={},action={},oldOwner={}",sceneId,action,oldOwner);

        if (Objects.isNull(sceneId)) {
            throw new HTestAutoException("场景ID不能为空！");
        }

        //1、获取场景信息，注意看是否为最新的信息
        StandardMockSceneDetail mockSceneDetail = standardMockSceneService.getStandardMockSceneDetail(sceneId);
        if (Objects.isNull(mockSceneDetail)) {
            throw new HTestAutoException("该Mock场景不存在！");
        }

        //若不是【MOCK变更通知开关】的变更，且通知开关未开启，则不发送通知
        if(!SceneChangeActionEnum.noticeFlagActionSet().contains(action) && mockSceneDetail.getNoticeFlag()==0){
            return;
        }

        //获取责任人
        String owner = mockSceneDetail.getOwner();
        //更新人
        if(StringUtils.isEmpty(updatedBy)){
            updatedBy = ParameterThreadLocal.getName();
        }
        //获取关注人，多个关注人用逗号分割
        List<String> userList = mockSceneDetail.getUserList();

        if(SceneChangeActionEnum.OWNER_CHANGE.getDesc().equals(action)){
            if(StringUtils.isEmpty(oldOwner)){
                throw new HTestAutoException("场景变更动作为【场景负责人变更】，变更前责任人不能为null！");
            }
            //旧的负责人和新的负责人都为更新人，或者新旧负责人相同，不发送通知
            if(StringUtils.equals(oldOwner,owner)){
                log.info("新旧负责人相同，不发送通知！owner={},updatedBy={}",owner,updatedBy);
                return;
            }

        }

        //2、获取接口信息
        Long interfaceId = mockSceneDetail.getInterfaceId();
        StandardMockInterface mockInterface = standardMockInterfaceService.getStandardMockInterfaceDetail(interfaceId);
        if(mockInterface == null){
            throw new HTestAutoException("该Mock接口不存在！");
        }

        //3、获取应用信息
        Long applicationId = mockInterface.getApplicationId();
        StandardMockApplication mockApplication = standardMockApplicationService.getStandardMockApplicationDetail(applicationId);
        if(mockApplication == null){
            throw new HTestAutoException("该Mock应用不存在！");
        }

        Map<String,Object> params = new HashMap<>();
        params.put("noticeName","MOCK平台场景信息变更通知");
        params.put("appName",mockApplication.getAppName());
        params.put("env",mockApplication.getEnv());
        params.put("apiPath",mockInterface.getMethod()+" - "+mockInterface.getUrl());
        params.put("sceneName",mockSceneDetail.getScene());
        params.put("action",action);
        params.put("updatedBy",updatedBy);

        params.put("applicationId",applicationId);
        params.put("interfaceId",interfaceId);
        params.put("sceneId",sceneId);

        Map<String, Object> sendGroupMessage = new HashMap<>(params);

        //4.1、【负责人变更】，不通知关注人
        if(SceneChangeActionEnum.OWNER_CHANGE.getDesc().equals(action)){
            //旧责任人 不是 当前操作人，通知(A,A->B)
            if(!StringUtils.equals(oldOwner,updatedBy)){
                EmployeeResp employeeResp = innerSsoCacheService.getByCommonName(oldOwner);
                dingTalkService.sendMessageByRobot(DingTalkMsgTemplateEnum.MOCK_SCENE_CHANGED_NOTICE.getKey(),
                        employeeResp.getUserId(), sendGroupMessage);
            }
            //当前责任人 不是 当前操作人，也通知(A,A->B)
            if(!StringUtils.equals(owner,updatedBy)&&!StringUtils.equals(oldOwner,owner)){
                EmployeeResp employeeResp = innerSsoCacheService.getByCommonName(owner);
                dingTalkService.sendMessageByRobot(DingTalkMsgTemplateEnum.MOCK_SCENE_CHANGED_NOTICE.getKey(),
                        employeeResp.getUserId(), sendGroupMessage);
            }

            log.info("--End--发送场景变更通知！updatedBy={},oldOwner={},owner={}",updatedBy,oldOwner,owner);
            return;
        }

        //4.2、【启用/禁用/删除场景、来源变更、Mock变更通知开关】 通知责任人，关注人, 排除当前操作人
        //责任人不等于当前操作人，且关注人不包含责任人 ，通知
        HashSet<String> userSet = new HashSet<>();
        userSet.add(owner);

        if(CollectionUtils.isNotEmpty(userList)){
            userSet.addAll(userList);
        }

        for (String user : userSet) {
            if(StringUtils.equals(user, updatedBy)){
                continue;
            }
            EmployeeResp employeeResp = innerSsoCacheService.getByCommonName(user);
            if (!Objects.isNull(employeeResp)) {
                dingTalkService.sendMessageByRobot(DingTalkMsgTemplateEnum.MOCK_SCENE_CHANGED_NOTICE.getKey(),
                        employeeResp.getUserId(), sendGroupMessage);
            }
        }

        log.info("--End--发送场景变更通知！updatedBy={},userSet={}",updatedBy, JSON.toJSONString(userSet));

    }


    //场景规则变更通知
    public void sceneRuleChangeNotice() {

        List<StandardMockRule> changeMockRules = standardMockRuleService.getTenMinStandardMockRule();
        if(CollectionUtils.isEmpty(changeMockRules)){
            return;
        }
        //Map<Long, List<StandardMockRule>> collect = changeMockRules.stream().collect(Collectors.groupingBy(StandardMockRule::getSceneId));

        //按照场景分组，每个场景下只取最新的一条记录即可，最新记录即为第一条记录
        Map<Long, StandardMockRule> newUpdateMockRules = changeMockRules.stream()
                .collect(Collectors.toMap(StandardMockRule::getSceneId, Function.identity(), (k1, k2) -> k1));


        newUpdateMockRules.forEach((sceneId, mockRule) -> {
            //发送场景变更通知
            this.sendMockChangeNotice(sceneId, SceneChangeActionEnum.RULE_CHANGE.getDesc(), null,mockRule.getUpdatedBy());

        });

    }

    //场景响应参数变更通知
    public void sceneRespChangeNotice() {

        List<StandardMockRuleResp> changeMockResps = standardMockRuleRespService.getTenMinMockRuleRespList();
        if(CollectionUtils.isEmpty(changeMockResps)){
            return;
        }

        //按照场景分组，每个场景下只取最新的一条记录即可，最新记录即为第一条记录
        Map<Long, StandardMockRuleResp> newUpdateMockRules = changeMockResps.stream()
                .collect(Collectors.toMap(StandardMockRuleResp::getSceneId, Function.identity(), (k1, k2) -> k1));


        newUpdateMockRules.forEach((sceneId, mockResp) -> {
            //发送场景变更通知
            this.sendMockChangeNotice(sceneId, SceneChangeActionEnum.RESP_CHANGE.getDesc(), null,mockResp.getUpdatedBy());

        });

    }

    public void sceneChangeNotice() {

        //场景规则变更通知
        this.sceneRuleChangeNotice();
        //响应参数变更通知
        this.sceneRespChangeNotice();
    }






}
