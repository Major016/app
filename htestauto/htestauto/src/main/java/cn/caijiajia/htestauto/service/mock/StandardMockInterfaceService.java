package cn.caijiajia.htestauto.service.mock;

import cn.caijiajia.apicenter.common.dto.ApiDocBase;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.QueryApiListReq;
import cn.caijiajia.htestauto.common.req.QueryEntityReq;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockInterfaceReq;
import cn.caijiajia.htestauto.common.req.mock.QueryStandardMockSceneLogListReq;
import cn.caijiajia.htestauto.common.resp.StandardMockInterfaceAndApp;
import cn.caijiajia.htestauto.common.resp.StandardMockReplyLogResp;
import cn.caijiajia.htestauto.common.vo.EntityBasicVO;
import cn.caijiajia.htestauto.domain.StandardMockInterface;
import cn.caijiajia.htestauto.domain.StandardMockReplyLog;
import cn.caijiajia.htestauto.domain.StandardMockScene;
import cn.caijiajia.htestauto.dto.enums.EntityTypeEnum;
import cn.caijiajia.htestauto.dto.enums.IsDelEnum;
import cn.caijiajia.htestauto.dto.enums.MockInterfaceSourceEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.StandardMockInterfaceMapper;
import cn.caijiajia.htestauto.mapper.StandardMockReplyLogMapper;
import cn.caijiajia.htestauto.mapper.StandardMockSceneMapper;
import cn.caijiajia.htestauto.service.ApiCenterService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StandardMockInterfaceService {

    @Resource
    private StandardMockInterfaceMapper standardMockInterfaceMapper;

    @Resource
    private StandardMockReplyLogMapper standardMockReplyLogMapper;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    @Resource
    private ApiCenterService apiCenterService;

    public List<StandardMockInterface> queryList(QueryStandardMockInterfaceReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Condition<StandardMockInterface> condition = new Condition<>(StandardMockInterface.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(StandardMockInterface::getName, "%" + req.getName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getUrl())) {
            condition.and().andLike(StandardMockInterface::getUrl, "%" + req.getUrl() + "%");
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            condition.and().andEqual(StandardMockInterface::getUpdatedBy, req.getUpdatedBy());
        }
        if (Objects.nonNull(req.getSwitchFlag())) {
            condition.and().andIn(StandardMockInterface::getSwitchFlag, req.getSwitchFlag());
        }
        if (Objects.nonNull(req.getSource())) {
            condition.and().andIn(StandardMockInterface::getSource, req.getSource());
        }
        if (StringUtils.isNotEmpty(req.getEntityId())) {
            condition.and().andEqual(StandardMockInterface::getEntityId, req.getEntityId());
        }
        // 应用ID
        if (Objects.nonNull(req.getApplicationId())) {
            condition.and().andEqual(StandardMockInterface::getApplicationId, req.getApplicationId());
        }
        // 未删除的
        condition.and().andEqual(StandardMockInterface::getIsDel, IsDelEnum.UN_DEL.getCode());
        Hints<StandardMockInterface> hints = new Hints<>();
        hints.addSort(req.getSortBy(), Direction.valueOf(req.getDirect()));
        return standardMockInterfaceMapper.findAllByConditionHints(condition, hints);
    }


    public PageInfo<StandardMockInterface> queryListPage(QueryStandardMockInterfaceReq req) {
        return CommonRespUtils.buildPageResult(this.queryList(req));
    }

    private void checkHttpMethod(StandardMockInterface req) {
        if (StringUtils.isNotEmpty(req.getMethod())) {
            // 判断req.getMethod是否在HttpMethod
            boolean flag = false;
            for (HttpMethod httpMethod : HttpMethod.values()) {
                if (httpMethod.name().equals(req.getMethod())) {
                    flag = true;
                    break;
                }
            }
            if (!flag) {
                throw new HTestAutoException("请求方法错误或需要大写！");
            }
        }
    }

    public Long addStandardMockInterface(StandardMockInterface addReq) {
        if (Objects.isNull(addReq.getApplicationId())) {
            throw new HTestAutoException("应用ID不能为空！");
        }
        // EntityId为空
        if (MockInterfaceSourceEnum.API_CENTER.getCode().equals(addReq.getSource()) && StringUtils.isEmpty(addReq.getEntityId())) {
            throw new HTestAutoException("API平台接口ID不能为空！");
        }
        if (StringUtils.isEmpty(addReq.getUrl()) || StringUtils.isEmpty(addReq.getMethod())) {
            throw new HTestAutoException("接口URL和请求方法不能为空！");
        }
        StandardMockInterface findStandardMockInterface = findOneStandardMockInterfaceByCondition(addReq.getUrl(), addReq.getMethod(), addReq.getApplicationId(), IsDelEnum.UN_DEL.getCode());
        if (Objects.nonNull(findStandardMockInterface)) {
            throw new HTestAutoException("该接口已存在！");
        }
        checkHttpMethod(addReq);
        StandardMockInterface standardMockInterface = new StandardMockInterface();
        BeanUtils.copyProperties(addReq, standardMockInterface);
        standardMockInterface.setCreatedBy(ParameterThreadLocal.getName());
        standardMockInterface.setUpdatedBy(ParameterThreadLocal.getName());
        standardMockInterfaceMapper.save(standardMockInterface);
        return standardMockInterface.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public Long updateStandardMockInterface(StandardMockInterface updateReq) {
        if (Objects.isNull(updateReq.getId()) || Objects.isNull(updateReq.getApplicationId())) {
            throw new HTestAutoException("ID或者应用ID不能为空！");
        }

        StandardMockInterface findStandardMockInterface = standardMockInterfaceMapper.findByPrimaryKey(updateReq.getId());
        if (Objects.isNull(findStandardMockInterface)) {
            throw new HTestAutoException("该Mock接口不存在！");
        }
        StandardMockInterface haveStandardInterface = findOneStandardMockInterfaceByCondition(updateReq.getUrl(), updateReq.getMethod(), updateReq.getApplicationId(), IsDelEnum.UN_DEL.getCode());
        if (updateReq.getSource() != null && Objects.nonNull(haveStandardInterface) && !haveStandardInterface.getId().equals(updateReq.getId()) ) {
            throw new HTestAutoException("该接口已存在！");
        }
        checkHttpMethod(updateReq);
        BeanUtils.copyProperties(updateReq, findStandardMockInterface);
        findStandardMockInterface.setUpdatedBy(ParameterThreadLocal.getName());
        findStandardMockInterface.setUpdatedAt(null);
        standardMockInterfaceMapper.updateByPrimaryKey(findStandardMockInterface);
        if (Objects.equals(IsDelEnum.IS_DEL.getCode(), updateReq.getIsDel())) {
            // 删除接口下所有场景
            Condition<StandardMockScene> sceneCondition = new Condition<>(StandardMockScene.class);
            sceneCondition.and().andEqual(StandardMockScene::getInterfaceId, findStandardMockInterface.getId());
            sceneCondition.and().andEqual(StandardMockScene::getIsDel, IsDelEnum.UN_DEL.getCode());
            List<StandardMockScene> scenes = standardMockSceneMapper.findAllByCondition(sceneCondition);
            
            if (CollectionUtils.isNotEmpty(scenes)) {
                for (StandardMockScene scene : scenes) {
                    scene.setIsDel(IsDelEnum.IS_DEL.getCode());
                    scene.setUpdatedAt(null);
                    scene.setUpdatedBy(ParameterThreadLocal.getName());
                    standardMockSceneMapper.updateByPrimaryKey(scene);
                }
            }
        }
        return findStandardMockInterface.getId();
    }

    private StandardMockInterface findOneStandardMockInterfaceByCondition(String url, String method, Long applicationId, Integer isDel) {
        Condition<StandardMockInterface> condition = new Condition<>(StandardMockInterface.class);
        if (StringUtils.isNotEmpty(url)) {
            condition.and().andEqual(StandardMockInterface::getUrl, url);
        }
        if (StringUtils.isNotEmpty(method)) {
            condition.and().andEqual(StandardMockInterface::getMethod, method);
        }
        if (Objects.nonNull(applicationId)) {
            condition.and().andEqual(StandardMockInterface::getApplicationId, applicationId);
        }
        if (Objects.nonNull(isDel)) {
            condition.and().andEqual(StandardMockInterface::getIsDel, isDel);
        }
        return standardMockInterfaceMapper.findOne(condition);
    }

    public StandardMockInterface getStandardMockInterfaceDetail(Long id) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("ID不能为空！");
        }
        return standardMockInterfaceMapper.findByPrimaryKey(id);
    }

    public PageInfo<EntityBasicVO> queryApisList(QueryEntityReq req) {
        if (!EntityTypeEnum.API.getCode().equals(req.getType())) {
            throw new HTestAutoException("类型错误！");
        }
        //查询api
        PageInfo<EntityBasicVO> result = new PageInfo<>();
        QueryApiListReq queryEntityReq = new QueryApiListReq();
        if (StringUtils.isNotEmpty((req.getApiId()))) {
            queryEntityReq.setApiId(req.getApiId());
        }
        queryEntityReq.setContext(req.getApp());
        queryEntityReq.setApiName(req.getName());
        queryEntityReq.setUrl(req.getName());
        queryEntityReq.setPageNum(req.getPageNum());
        queryEntityReq.setPageSize(req.getPageSize());
        PageInfo<ApiDocBase> apiList = apiCenterService.listByPage(queryEntityReq);
        BeanUtils.copyProperties(apiList, result);
        result.setList(this.buildEntityBasicV1(req.getApp(), apiList.getList()));
        return result;
    }

    private List<EntityBasicVO> buildEntityBasicV1(String app, List<ApiDocBase> apiDocBaseList) {
        if (CollectionUtils.isEmpty(apiDocBaseList)) {
            return Collections.emptyList();
        }
        return apiDocBaseList.stream().map(apiDocBase -> EntityBasicVO.builder()
                .entityId(apiDocBase.getApiId())
                .entityApp(app)
                .entityVersion(apiDocBase.getApiVersion())
                .entityType(EntityTypeEnum.API.getCode())
                .entityName(apiDocBase.getApiName())
                .apiStatus(apiDocBase.getApiStatus().name())
                .apiPath(apiDocBase.getUrl())
                .apiMethod(apiDocBase.getMethod())
                .build()).collect(Collectors.toList());
    }

    public PageInfo<StandardMockReplyLog> queryMockInterfaceLogList(Long id, QueryStandardMockInterfaceReq req) {
        if (Objects.isNull(id)) {
            throw new HTestAutoException("接口ID不能为空！");
        }
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        Condition<StandardMockReplyLog> condition = new Condition<>(StandardMockReplyLog.class);
        condition.and().andEqual(StandardMockReplyLog::getInterfaceId, id);
        Hints<StandardMockReplyLog> hints = new Hints<>();
        hints.addSort("created_at", Direction.DESC);
        return CommonRespUtils.buildPageResult(standardMockReplyLogMapper.findAllByConditionHints(condition, hints));
    }

    /**
     * 查询Mock接口列表详情，包含应用信息
     * 
     * @param req 查询请求参数
     * @return 包含应用信息的Mock接口分页列表
     */
    public PageInfo<StandardMockInterfaceAndApp> queryListDetail(QueryStandardMockInterfaceReq req) {
        // 1. 获取Mock接口列表
        List<StandardMockInterfaceAndApp> result = standardMockInterfaceMapper.queryInterfaceListDetail(req);

        return CommonRespUtils.buildPageResult(result);
    }

    public PageInfo<StandardMockReplyLogResp> getMockSceneRespLogList(QueryStandardMockSceneLogListReq req) {

        PageHelper.startPage(req.getPageNum(), req.getPageSize());

        Condition<StandardMockReplyLog> condition = new Condition<>(StandardMockReplyLog.class);
        if (Objects.nonNull(req.getInterfaceId())) {
            condition.and().andEqual(StandardMockReplyLog::getInterfaceId, req.getInterfaceId());
        }
        if (StringUtils.isNotEmpty(req.getIsCurScene()) && req.getIsCurScene().equals("1") && req.getSceneId() != null) {
            condition.and().andEqual(StandardMockReplyLog::getSceneId, req.getSceneId());
        }
        Hints<StandardMockReplyLog> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        List<StandardMockReplyLog> standardMockReplyLogs = standardMockReplyLogMapper.findAllByConditionHints(condition, hints);
        PageInfo<StandardMockReplyLog> pageInfo = CommonRespUtils.buildPageResult(standardMockReplyLogs);

        PageInfo<StandardMockReplyLogResp> finalResult = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, finalResult);

        List<StandardMockReplyLogResp> standardMockReplyLogRespList = new ArrayList<>(standardMockReplyLogs.size());
        if (CollectionUtils.isNotEmpty(standardMockReplyLogs)) {
            standardMockReplyLogs.forEach(standardMockReplyLog -> {
                StandardMockReplyLogResp standardMockReplyLogResp = new StandardMockReplyLogResp();
                BeanUtils.copyProperties(standardMockReplyLog, standardMockReplyLogResp);
                standardMockReplyLogResp.setIsCurScene(Objects.nonNull(req.getSceneId()) && Objects.nonNull(standardMockReplyLog.getSceneId()) && req.getSceneId().equals(standardMockReplyLog.getSceneId()));
                if (Objects.nonNull(req.getSceneId()) && Objects.nonNull(standardMockReplyLog.getSceneId())) {
                    StandardMockScene standardMockScene = standardMockSceneMapper.findByPrimaryKey(standardMockReplyLog.getSceneId());
                    if (Objects.nonNull(standardMockScene)) {
                        standardMockReplyLogResp.setSceneName(standardMockScene.getScene());
                    }
                }
                standardMockReplyLogRespList.add(standardMockReplyLogResp);
            });
        }
        finalResult.setList(standardMockReplyLogRespList);
        return finalResult;
    }
}
