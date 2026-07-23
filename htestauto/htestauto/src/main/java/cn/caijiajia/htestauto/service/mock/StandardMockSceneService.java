package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.apicenter.common.dto.ApiVerisonDto;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockSceneReq;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneAndInterface;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneDetail;
import cn.caijiajia.htestauto.domain.*;
import cn.caijiajia.htestauto.dto.enums.*;
import cn.caijiajia.htestauto.enums.ApiStatus;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.*;
import cn.caijiajia.htestauto.service.ApiCenterService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StandardMockSceneService {

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    @Resource
    private StandardMockRuleConfigMapper standardMockRuleConfigMapper;

    @Resource
    private StandardMockRuleRespMapper standardMockRuleRespMapper;

    @Resource
    private StandardMockApplicationMapper standardMockApplicationMapper;

    @Resource
    private StandardMockInterfaceService standardMockInterfaceService;

    @Resource
    private ApiCenterService apiCenterService;

    @Resource
    private MockRespDataService mockRespDataService;

    @Resource
    private MockChangeNoticeService mockChangeNoticeService;

    public PageInfo<StandardMockScene> queryListPage(QueryStandardMockSceneReq req) {
        return CommonRespUtils.buildPageResult(this.queryList(req));
    }

    public List<StandardMockScene> queryList(QueryStandardMockSceneReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Condition<StandardMockScene> condition = new Condition<>(StandardMockScene.class);
        if (StringUtils.isNotBlank(req.getScene())) {
            condition.and().andLike(StandardMockScene::getScene, "%" + req.getScene() + "%");
        }
        if (Objects.nonNull(req.getSwitchFlag())) {
            condition.and().andIn(StandardMockScene::getSwitchFlag, req.getSwitchFlag());
        }
        if (Objects.nonNull(req.getSource())) {
            condition.and().andIn(StandardMockScene::getSource, req.getSource());
        }
        if (StringUtils.isNotBlank(req.getEntityId())) {
            condition.and().andEqual(StandardMockScene::getEntityId, req.getEntityId());
        }
        if (StringUtils.isNotBlank(req.getOwner())) {
            condition.and().andEqual(StandardMockScene::getOwner, req.getOwner());
        }
        if (Objects.nonNull(req.getPriority())) {
            condition.and().andEqual(StandardMockScene::getPriority, req.getPriority());
        }
        if (Objects.nonNull(req.getStatusCode())) {
            condition.and().andEqual(StandardMockScene::getStatusCode, req.getStatusCode());
        }
        // 接口ID
        if (Objects.nonNull(req.getInterfaceId())) {
            condition.and().andEqual(StandardMockScene::getInterfaceId, req.getInterfaceId());
        }
        // 非删除的
        condition.and().andEqual(StandardMockScene::getIsDel, IsDelEnum.UN_DEL.getCode());
        Hints<StandardMockScene> hints = new Hints<>();
        hints.addSort(req.getSortBy(), Direction.valueOf(req.getDirect()));
        return standardMockSceneMapper.findAllByConditionHints(condition, hints);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long addStandardMockScene(StandardMockScene addReq) {
        if (Objects.isNull(addReq.getInterfaceId())) {
            throw new HTestAutoException("接口ID不能为空！");
        }
        if (StringUtils.isEmpty(addReq.getScene())) {
            throw new HTestAutoException("场景不能为空！");
        }
        if (Objects.isNull(addReq.getStatusCode())) {
            throw new HTestAutoException("状态码不能为空！");
        }
        if (Objects.isNull(addReq.getSource())) {
            throw new HTestAutoException("场景来源不能为空！");
        }
        checkStatusCode(addReq);
        StandardMockScene standardMockScene = new StandardMockScene();
        BeanUtils.copyProperties(addReq, standardMockScene);
        // 新建场景默认关闭
        standardMockScene.setSwitchFlag(0);
        standardMockScene.setCreatedBy(ParameterThreadLocal.getName());
        standardMockScene.setUpdatedBy(ParameterThreadLocal.getName());
        standardMockScene.setOwner(ParameterThreadLocal.getName());
        // 1、先判断场景的来源：0、API平台；1、自定义。API平台需要去校验，接口的来源：0、API平台；1、自定义。
        //添加接口id 和版本
        StandardMockInterface mockInterfaceDetail = standardMockInterfaceService.getStandardMockInterfaceDetail(addReq.getInterfaceId());

        if(Objects.isNull(mockInterfaceDetail)){
            throw new HTestAutoException("该Mock接口不存在！");
        }
        if (MockInterfaceSourceEnum.API_CENTER.getCode().equals(mockInterfaceDetail.getSource()) && StringUtils.isEmpty(mockInterfaceDetail.getEntityId())) {
            throw new HTestAutoException("该Mock接口API平台EntityId不存在！");
        }
        // 接口为自定义，场景来源为API平台报错
        if (MockInterfaceSourceEnum.AUTO.getCode().equals(mockInterfaceDetail.getSource()) && MockInterfaceSourceEnum.API_CENTER.getCode().equals(addReq.getSource())) {
            throw new HTestAutoException("接口来源为自定义的不能够添加来源为API平台的场景！");
        }
        // 接口来源：API平台， 场景来源API平台
        if (MockInterfaceSourceEnum.API_CENTER.getCode().equals(mockInterfaceDetail.getSource()) && MockInterfaceSourceEnum.API_CENTER.getCode().equals(addReq.getSource())) {
            //根据接口的entity_id查询到接口的最新版本
            List<ApiVerisonDto> apiVersions = apiCenterService.getApiVersions(mockInterfaceDetail.getEntityId(), false);
            if(CollectionUtils.isEmpty(apiVersions)){
                throw new HTestAutoException("该Mock接口不存在！");
            }

            //查找上线的最新版本，若没有则取第一个最新版本
            ApiVerisonDto apiVerisonDto = apiVersions.stream()
                    .filter(api -> ApiStatus.ONLINE.name().equals(api.getApiStatus().name()))
                    .findFirst()
                    .orElse(null);

            if(apiVerisonDto == null){
                apiVerisonDto=apiVersions.get(0);
            }
            standardMockScene.setEntityId(mockInterfaceDetail.getEntityId());
            standardMockScene.setEntityVersion(apiVerisonDto.getApiVersion());
        }
        // 1、设置优先级
        Integer maxPriority = findMaxPriority(addReq.getInterfaceId());
        standardMockScene.setPriority(maxPriority);
        standardMockSceneMapper.save(standardMockScene);
        //初始化resp的header头
        initStandardMockSceneRespHeader(standardMockScene);
        //初始化sit环境数据
        mockRespDataService.initMockRespData(standardMockScene);

        return standardMockScene.getId();
    }

    private Integer findMaxPriority(Long interfaceId) {
        Condition<StandardMockScene> condition = new Condition<>(StandardMockScene.class);
        condition.and().andEqual(StandardMockScene::getInterfaceId, interfaceId);
        condition.and().andEqual(StandardMockScene::getIsDel, IsDelEnum.UN_DEL.getCode());
        Hints<CaseDataAssert> hints = new Hints<>();
        hints.addSort("priority", Direction.DESC);
        List<StandardMockScene> standardMockScenes = standardMockSceneMapper.findAllByConditionHints(condition, hints);
        // 第一个场景返回1
        if(CollectionUtils.isEmpty(standardMockScenes)){
            return 1;
        } else {
            // 最大Priority+1
            return standardMockScenes.get(0).getPriority() + 1;
        }
    }

    private void initStandardMockSceneRespHeader(StandardMockScene standardMockScene) {
        StandardMockRuleResp standardMockRuleResp = new StandardMockRuleResp();
        standardMockRuleResp.setSceneId(standardMockScene.getId());
        standardMockRuleResp.setCreatedBy(ParameterThreadLocal.getName());
        standardMockRuleResp.setUpdatedBy(ParameterThreadLocal.getName());
        standardMockRuleResp.setHeader("{\"content-type\": \"application/json;charset=UTF-8\"}");
        standardMockRuleRespMapper.save(standardMockRuleResp);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long updateStandardMockScene(Long id, StandardMockScene updateReq) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("ID不能为空！");
        }
        StandardMockScene findStandardMockScene = standardMockSceneMapper.findByPrimaryKey(id);
        if (Objects.isNull(findStandardMockScene)) {
            throw new HTestAutoException("该Mock场景不存在！");
        }
        checkStatusCode(updateReq);
        checkRuleTemplate(findStandardMockScene, updateReq);

        //旧负责人
        String oldOwner=findStandardMockScene.getOwner();
        //旧Mock变更通知
        Integer oldNoticeFlag = findStandardMockScene.getNoticeFlag();
        Integer oldSwitchFlag = findStandardMockScene.getSwitchFlag();
        Integer oldSource = findStandardMockScene.getSource();
        //更新人
        String updatedBy = ParameterThreadLocal.getName();

        //编辑时【切换场景来源】且【场景来源与之前不同】，才会判断
        if(updateReq.getSource() != null && !updateReq.getSource().equals(oldSource)){
            //查询接口id 和版本
            StandardMockInterface mockInterfaceDetail = standardMockInterfaceService.getStandardMockInterfaceDetail(findStandardMockScene.getInterfaceId());
            if(Objects.isNull(mockInterfaceDetail)){
                throw new HTestAutoException("该Mock接口不存在！");
            }
            if (MockInterfaceSourceEnum.API_CENTER.getCode().equals(mockInterfaceDetail.getSource()) && StringUtils.isEmpty(mockInterfaceDetail.getEntityId())) {
                throw new HTestAutoException("该Mock接口API平台EntityId不存在！");
            }
            // 接口为自定义，场景来源为API平台报错
            if (MockInterfaceSourceEnum.AUTO.getCode().equals(mockInterfaceDetail.getSource()) && MockInterfaceSourceEnum.API_CENTER.getCode().equals(updateReq.getSource())) {
                throw new HTestAutoException("接口来源为-自定义的，不能够添加来源为-API平台的场景！");
            }

            //场景响应来源：自定义->为API平台
            if (MockInterfaceSourceEnum.API_CENTER.getCode().equals(updateReq.getSource())) {
                //根据接口的entity_id查询到接口的最新版本
                List<ApiVerisonDto> apiVersions = apiCenterService.getApiVersions(mockInterfaceDetail.getEntityId(), false);
                if(CollectionUtils.isEmpty(apiVersions)){
                    throw new HTestAutoException("该Mock接口不存在！");
                }

                //查找上线的最新版本，若没有则取第一个最新版本
                ApiVerisonDto apiVerisonDto = apiVersions.stream()
                        .filter(api -> ApiStatus.ONLINE.name().equals(api.getApiStatus().name()))
                        .findFirst()
                        .orElse(null);

                if(apiVerisonDto == null){
                    apiVerisonDto=apiVersions.get(0);
                }
                //设置entity_id和entity_version
                updateReq.setEntityId(mockInterfaceDetail.getEntityId());
                updateReq.setEntityVersion(apiVerisonDto.getApiVersion());

                BeanUtils.copyProperties(updateReq, findStandardMockScene);
                findStandardMockScene.setId(id);
                //初始化sit环境数据
                mockRespDataService.initMockRespData(findStandardMockScene);
            } else {
                //场景响应来源：API平台->自定义
                BeanUtils.copyProperties(updateReq, findStandardMockScene);
                //清空 接口id 和版本
                findStandardMockScene.setEntityId("");
                findStandardMockScene.setEntityVersion("");
                //切换应答来源时，需要清空对应应答数据
                mockRespDataService.deleteAllbySceneId(id);
            }

        }else{
            BeanUtils.copyProperties(updateReq, findStandardMockScene);
        }

        if (Objects.nonNull(updateReq.getIsTimeout()) && updateReq.getIsTimeout() == 0) {
            findStandardMockScene.setTimeout(0L);
        }

        findStandardMockScene.setId(id);
        findStandardMockScene.setUpdatedBy(ParameterThreadLocal.getName());
        findStandardMockScene.setUpdatedAt(null);
        standardMockSceneMapper.updateByPrimaryKey(findStandardMockScene);

        //todo 请求入口有修改，处理其中的参数化参数

        //Mock变更通知开关：0-关闭 则直接返回，不做通知处理
        if(oldNoticeFlag==0 && updateReq.getNoticeFlag()==null){
            return findStandardMockScene.getId();
        }

        //todo 场景参数变更通知
        //1、Mock变更通知开关变更 【且与旧值不同】 ，则发送通知 {"noticeFlag":1} {"noticeFlag":0}
        if(updateReq.getNoticeFlag()!=null && !updateReq.getNoticeFlag().equals(oldNoticeFlag)){
            String action=SceneChangeActionEnum.NOTICE_FLAG_ENABLE.getDesc();
            if(updateReq.getNoticeFlag()==0){
                action=SceneChangeActionEnum.NOTICE_FLAG_DISABLE.getDesc();
            }
            mockChangeNoticeService.sendMockChangeNotice(id,action,null,null);
        }

        //1、启用场景 通知责任人，关注人 {"id":7,"switchFlag":1,"interfaceId":"8"}
        if(updateReq.getSwitchFlag()!=null && updateReq.getSwitchFlag() == CommonSwitchEnum.YES.getCode()
            && !updateReq.getSwitchFlag().equals(oldSwitchFlag)){
            mockChangeNoticeService.sendMockChangeNotice(id,SceneChangeActionEnum.ENABLE.getDesc(),null,null);
        }
        //2、禁用场景 通知责任人，关注人 {"id":7,"switchFlag":0,"interfaceId":"8"}
        if(updateReq.getSwitchFlag()!=null && updateReq.getSwitchFlag() == CommonSwitchEnum.NO.getCode()){
            mockChangeNoticeService.sendMockChangeNotice(id,SceneChangeActionEnum.DISABLE.getDesc(),null,null);
        }

        //3、删除场景，通知责任人，关注人    {"id":37,"interfaceId":"26","isDel":1}
        if(updateReq.getIsDel() == IsDelEnum.IS_DEL.getCode()){
            //逻辑删除，所以删除后表中依然有数据，则发送通知后可以查询到表中数据
            mockChangeNoticeService.sendMockChangeNotice(id,SceneChangeActionEnum.DEL.getDesc(),null,null);
        }

        //4、负责人变更，通知修改前责任人 {"owner":"陈金成"}
        if(updateReq.getOwner() != null && !StringUtils.equals(updateReq.getOwner(),oldOwner)){
            mockChangeNoticeService.sendMockChangeNotice(id,SceneChangeActionEnum.OWNER_CHANGE.getDesc(),oldOwner,null);
        }

        //5、来源变更 {"source":1},新旧来源不同
        if(updateReq.getSource() != null && !updateReq.getSource().equals(oldSource)){
            mockChangeNoticeService.sendMockChangeNotice(id,SceneChangeActionEnum.SOURCE_CHANGE.getDesc(),null,null);
        }

        return findStandardMockScene.getId();
    }

    private void checkRuleTemplate(StandardMockScene findStandardMockScene,StandardMockScene updateReq) {
        Condition<StandardMockScene> condition = new Condition<>(StandardMockScene.class);
        condition.and().andEqual(StandardMockScene::getInterfaceId, findStandardMockScene.getInterfaceId());
        condition.and().andEqual(StandardMockScene::getSwitchFlag, CommonSwitchEnum.YES.getCode());
        List<StandardMockScene> standardMockScenes = standardMockSceneMapper.findAllByCondition(condition);
        if (CollectionUtils.isNotEmpty(standardMockScenes)) {
            List<StandardMockScene> ruleTemplateIsEmpty = standardMockScenes.stream().filter(standardMockScene -> StringUtils.isEmpty(standardMockScene.getRuleTemplate())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(ruleTemplateIsEmpty) && CommonSwitchEnum.YES.getCode().equals(updateReq.getSwitchFlag()) && StringUtils.isEmpty(findStandardMockScene.getRuleTemplate())) {
                throw new HTestAutoException("已经存在无策略的场景！场景名称：" + ruleTemplateIsEmpty.get(0).getScene());
            }
        }
    }

    public StandardMockSceneDetail getStandardMockSceneDetail(Long id) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("ID不能为空！");
        }
        StandardMockScene findStandardMockScene = standardMockSceneMapper.findByPrimaryKey(id);
        if (Objects.isNull(findStandardMockScene)) {
            throw new HTestAutoException("该Mock场景不存在！");
        }
        StandardMockSceneDetail result = new StandardMockSceneDetail();
        BeanUtils.copyProperties(findStandardMockScene, result);
        if (StringUtils.isNotEmpty(findStandardMockScene.getNoticer())) {
            result.setUserList(Arrays.asList(findStandardMockScene.getNoticer().split(",")));
        }
        //填充接口路径和接口名称
        Long interfaceId = result.getInterfaceId();
        if(interfaceId == null){
            throw new HTestAutoException("该场景InterfaceId不能为空！");
        }

        StandardMockInterface mockInterfaceDetail = standardMockInterfaceService.getStandardMockInterfaceDetail(interfaceId);

        if(mockInterfaceDetail == null){
            throw new HTestAutoException("该场景对应接口不存在！");
        }

        result.setEntityPath(mockInterfaceDetail.getUrl());
        result.setMethod(mockInterfaceDetail.getMethod());
        result.setEntityName(mockInterfaceDetail.getUrl()+"-"+mockInterfaceDetail.getName());

        return result;
    }

    public StandardMockScene findStandardMockScene(Long id) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("ID不能为空！");
        }
        StandardMockScene findStandardMockScene = standardMockSceneMapper.findByPrimaryKey(id);
        return findStandardMockScene;
    }

    public void checkStatusCode(StandardMockScene req) {
        if (Objects.isNull(req.getStatusCode())) {
            return;
        }
        boolean flag = false;
        for (HttpStatus httpStatus : HttpStatus.values()) {
            if (httpStatus.value() == req.getStatusCode()) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            throw new HTestAutoException("状态码错误！");
        }
    }

    public List<StandardMockRuleConfig> getRuleFuncConfig(String type, String column) {
        if (StringUtils.isBlank(type) || StringUtils.isBlank(column)) {
            return Collections.emptyList();
        }
        Condition<StandardMockRuleConfig> condition = new Condition<>(StandardMockRuleConfig.class);
        condition.and().andEqual(StandardMockRuleConfig::getType, type);
        condition.and().andEqual(StandardMockRuleConfig::getTypeColumn, column);
        condition.and().andEqual(StandardMockRuleConfig::getIsDel, IsDelEnum.UN_DEL.getCode());
        return standardMockRuleConfigMapper.findAllByCondition(condition);
    }

    public List<StandardMockRuleConfig> getRuleOperationConfig(String type, String column, String functionType) {
        if (StringUtils.isBlank(type) || StringUtils.isBlank(column) || StringUtils.isBlank(functionType)) {
            return Collections.emptyList();
        }
        Condition<StandardMockRuleConfig> condition = new Condition<>(StandardMockRuleConfig.class);
        condition.and().andEqual(StandardMockRuleConfig::getType, type);
        condition.and().andEqual(StandardMockRuleConfig::getTypeColumn, column);
        condition.and().andEqual(StandardMockRuleConfig::getFunctionType, functionType);
        condition.and().andEqual(StandardMockRuleConfig::getIsDel, IsDelEnum.UN_DEL.getCode());
        return standardMockRuleConfigMapper.findAllByCondition(condition);
    }

    /**
     * 查询Mock场景列表详情
     * 包含接口信息和应用信息
     *
     * @param req 查询请求参数
     * @return 分页的场景详情列表
     */
    public PageInfo<StandardMockSceneAndInterface> queryListDetail(QueryStandardMockSceneReq req) {
        // 1. 查询基础场景列表
        List<StandardMockSceneAndInterface> resultList = standardMockSceneMapper.querySceneListDetail(req);

        return CommonRespUtils.buildPageResult(resultList);
    }

    public void setStandardMockSceneSort(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        int start = getMinSort(ids);
        for (Long id : ids) {
            StandardMockScene standardMockScene = new StandardMockScene();
            standardMockScene.setId(id);
            standardMockScene.setPriority(start);
            standardMockSceneMapper.updateByPrimaryKey(standardMockScene);
            start++;
        }
    }

    /** 获取指定ID集合的最小sort */
    private Integer getMinSort(List<Long> ids) {
        Condition<StandardMockScene> condition = new Condition<>(StandardMockScene.class);
        condition.and().andIn(StandardMockScene::getId, ids);
        condition.and().andEqual(StandardMockScene::getIsDel, IsDelEnum.UN_DEL.getCode());
        Hints<CaseDataAssert> hints = new Hints<>();
        hints.addSort("priority", Direction.ASC);
        List<StandardMockScene> sceneList = standardMockSceneMapper.findAllByConditionHints(condition, hints);
        return sceneList.get(0).getPriority();
    }
}
