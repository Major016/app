package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.AddCaseActionReq;
import cn.caijiajia.htestauto.common.req.QueryCaseActionReq;
import cn.caijiajia.htestauto.common.req.UpdateCaseActionReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.StandardMockSceneAndInterface;
import cn.caijiajia.htestauto.common.vo.CaseActionInfoVO;
import cn.caijiajia.htestauto.common.vo.CasePreActionParamVO;
import cn.caijiajia.htestauto.common.vo.CasePreActionVO;
import cn.caijiajia.htestauto.domain.CaseDataAction;
import cn.caijiajia.htestauto.domain.ConfDatasource;
import cn.caijiajia.htestauto.dto.CaseActionParamDTO;
import cn.caijiajia.htestauto.dto.ValueDetailDTO;
import cn.caijiajia.htestauto.dto.enums.CaseActionType;
import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseDataActionMapper;
import cn.caijiajia.htestauto.mapper.StandardMockSceneMapper;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import cn.caijiajia.htestauto.utils.HTestAutoUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.ImmutableList;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/19
 */
@Service
public class CaseDataActionService {

    @Resource
    private CaseDataActionMapper caseDataActionMapper;

    @Resource
    private ConfDatasourceService confDatasourceService;

    @Resource
    private StandardMockSceneMapper standardMockSceneMapper;

    /** 新增前后置动作 */
    public CommonResp<Long> addCaseAction(AddCaseActionReq req) {

        if (Objects.isNull(req)) {
            throw new HTestAutoException("请求参数不能为空！");
        }

        if(req.getType()==3){
            if(CollectionUtils.isNotEmpty(req.getInputParam())){
                List<CaseActionParamDTO> inputParam = req.getInputParam();
                if(CollectionUtils.isNotEmpty(inputParam)){
                    List<ValueDetailDTO> valueDetailList = inputParam.stream()
                            .filter(param -> param.getValueDetail() != null)
                            .map(CaseActionParamDTO::getValueDetail)
                            .collect(Collectors.toList());
                    if(CollectionUtils.isNotEmpty(valueDetailList)){
                        for(ValueDetailDTO valueDetail:valueDetailList){
                            String type = valueDetail.getType();
                            if(!ValueDetailTypeEnum.FUNCTION.getAlias().equals(type)){
                                return CommonRespUtils.error(1001,"前后置动作只支持添加根节点为函数");
                            }
                        }
                    }
                }
            }
        }
        CaseDataAction caseDataAction = new CaseDataAction();
        BeanUtils.copyProperties(req, caseDataAction);

        if (CollectionUtils.isNotEmpty(req.getInputParam())) {
            caseDataAction.setInputParam(JSON.toJSONString(req.getInputParam()));
        }
        if (CollectionUtils.isNotEmpty(req.getOutputParam())) {
            caseDataAction.setOutputParam(JSON.toJSONString(req.getOutputParam()));
        }
        //sort+1
        List<CaseDataAction> actionList = this.getByCaseId(req.getCaseId(), req.getCategory(), req.getEnv());
        Integer maxSort = 0;
        if (CollectionUtils.isNotEmpty(actionList)) {
            maxSort = actionList.get(actionList.size()-1).getSort();
        }
        caseDataAction.setSort(maxSort + 1);
        String actionKey = EncryptUtils.geneMd5(System.currentTimeMillis() + caseDataAction.getContent());
        caseDataAction.setActionKey(actionKey);
        // return this.add(caseDataAction);
        // 前后置Mock
        if (req.getType()==4 && req.getSyncAfterMock() != null && req.getSyncAfterMock() == 1) {
            CaseDataAction caseDataAfterAction = new CaseDataAction();
            BeanUtils.copyProperties(caseDataAction, caseDataAfterAction);
            // 后置默认为2
            caseDataAfterAction.setCategory(2);
            // 前置是开，那么后置就是关
            caseDataAfterAction.setDatasourceId(req.getDatasourceId() == 1 ? 0L : 1L);
            //sort+1
            List<CaseDataAction> actionAfterList = this.getByCaseId(req.getCaseId(), 2, req.getEnv());
            Integer maxAfterSort = 0;
            if (CollectionUtils.isNotEmpty(actionAfterList)) {
                maxAfterSort = actionAfterList.get(actionAfterList.size()-1).getSort();
            }
            caseDataAfterAction.setSort(maxAfterSort + 1);
            String actionAfterKey = EncryptUtils.geneMd5(System.currentTimeMillis() + caseDataAfterAction.getContent());
            caseDataAfterAction.setActionKey(actionAfterKey);

            this.add(caseDataAfterAction);
        }
        return CommonRespUtils.success(this.add(caseDataAction));
    }

    /** 修改前后置动作 */
    public void updateCaseAction(Long id, UpdateCaseActionReq req) {
        CaseDataAction caseDataAction = new CaseDataAction();
        BeanUtils.copyProperties(req, caseDataAction);
        caseDataAction.setId(id);
        if (CollectionUtils.isNotEmpty(req.getInputParam())) {
            caseDataAction.setInputParam(JSON.toJSONString(req.getInputParam()));
        }
        if (CollectionUtils.isNotEmpty(req.getOutputParam())) {
            caseDataAction.setOutputParam(JSON.toJSONString(req.getOutputParam()));
        }
        caseDataAction.setUpdatedBy(ParameterThreadLocal.getName());
        caseDataActionMapper.updateByPrimaryKey(caseDataAction);
    }

    /** 查询用例的前后置动作
     * @param caseId 用例ID
     * @param category 类型，前置动作/后置动作
     * @param env 环境
     * */
    public List<CaseDataAction> getByCaseId(Long caseId, Integer category, String env) {
        Condition<CaseDataAction> condition = new Condition<>(CaseDataAction.class);
        condition.and().andEqual(CaseDataAction::getCaseId, caseId);
        condition.and().andEqual(CaseDataAction::getEnv, env);
        if (category != null) {
            condition.and().andEqual(CaseDataAction::getCategory, category);
        }
        Hints<CaseDataAction> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return caseDataActionMapper.findAllByConditionHints(condition, hints);
    }

    /** 根据用例ID和环境删除前后置
     * @param caseId 用例ID
     * */
    public void deleteByCaseId(Long caseId) {
        Condition<CaseDataAction> condition = new Condition<>(CaseDataAction.class);
        condition.and().andEqual(CaseDataAction::getCaseId, caseId);
        caseDataActionMapper.delete(condition);
    }

    /** 查询指定用例中的前后置动作 */
    public PageInfo<CaseActionInfoVO> getCaseActionList(QueryCaseActionReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<CaseDataAction> actionList = this.getByCaseId(req.getCaseId(), req.getCategory(), req.getEnv());
        PageInfo<CaseDataAction> pageInfo = CommonRespUtils.buildPageResult(actionList);

        PageInfo<CaseActionInfoVO> finalResult = new PageInfo<>();
        BeanUtils.copyProperties(pageInfo, finalResult);

        List<CaseActionInfoVO> result = new ArrayList<>();
        List<Long> datasourceIds = actionList.stream().map(CaseDataAction::getDatasourceId).distinct().collect(Collectors.toList());
        List<ConfDatasource> datasourceList = confDatasourceService.getByIds(datasourceIds);
        Map<Long, ConfDatasource> map = datasourceList.stream().collect(Collectors.toMap(ConfDatasource::getId, Function.identity()));
        actionList.forEach(caseDataAction -> {
            CaseActionInfoVO caseActionInfoVO = new CaseActionInfoVO();
            BeanUtils.copyProperties(caseDataAction, caseActionInfoVO);
            String datasourceName = map.containsKey(caseDataAction.getDatasourceId()) ?
                    map.get(caseDataAction.getDatasourceId()).getName() : "";
            // Mock前后置
            if (caseDataAction.getType() == 4 && StringUtils.isNotEmpty(caseDataAction.getContent())) {
                caseActionInfoVO.setDatasourceName(getMockDatasourceName(caseDataAction));
            } else {
                caseActionInfoVO.setDatasourceName(datasourceName);
            }
            if (StringUtils.isNotEmpty(caseDataAction.getInputParam())) {
                caseActionInfoVO.setInputParam(JSON.parseArray(caseDataAction.getInputParam(), CaseActionParamDTO.class));
            }
            if (StringUtils.isNotEmpty(caseDataAction.getOutputParam())) {
                caseActionInfoVO.setOutputParam(JSON.parseArray(caseDataAction.getOutputParam(), CaseActionParamDTO.class));
            }
            result.add(caseActionInfoVO);
        });
        finalResult.setList(result);
        return finalResult;
    }

    /** 新增前置动作 */
    public Long add(CaseDataAction caseDataAction) {
        caseDataAction.setCreatedBy(ParameterThreadLocal.getName());
        caseDataAction.setUpdatedBy(ParameterThreadLocal.getName());
        caseDataActionMapper.save(caseDataAction);
        return caseDataAction.getId();
    }

    /** 删除前置动作 */
    public void deleteById(Long id) {
        caseDataActionMapper.deleteByPrimaryKey(id);
    }

    /** 前后置动作重新排序
     * */
    public void sortCaseAction(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        int start = getMinSort(ids);
        for (Long id : ids) {
            CaseDataAction action = new CaseDataAction();
            action.setId(id);
            action.setSort(start);
            caseDataActionMapper.updateByPrimaryKey(action);
            start++;
        }
    }

    /** 获取指定ID集合的最小sort */
    private Integer getMinSort(List<Long> ids) {
        Condition<CaseDataAction> condition = new Condition<>(CaseDataAction.class);
        condition.and().andIn(CaseDataAction::getId, ids);
        Hints<CaseDataAction> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        List<CaseDataAction> actionList = caseDataActionMapper.findAllByConditionHints(condition, hints);
        return actionList.get(0).getSort();
    }

    /** 获取当前用例前置动作，若当前为子用例，只查询自己的前置动作 */
    public List<CasePreActionVO> getPreActionVO(Long caseId, String env) {
        Condition<CaseDataAction> condition = new Condition<>(CaseDataAction.class);
        condition.and().andEqual(CaseDataAction::getCaseId, caseId);
        condition.and().andEqual(CaseDataAction::getEnv, env);
        condition.and().andEqual(CaseDataAction::getCategory, CaseActionType.PRE_ACTION.getCode());
        List<CaseDataAction> caseDataActionList = caseDataActionMapper.findAllByCondition(condition);
        return caseDataActionList.stream().map(this::convert).collect(Collectors.toList());
    }

    private CasePreActionVO convert(CaseDataAction caseDataAction) {
        CasePreActionVO result = new CasePreActionVO();
        result.setUniKey(HTestAutoUtils.getUUIDPrefix());
        result.setId(caseDataAction.getId());
        result.setActionKey(caseDataAction.getActionKey());
        result.setCaseId(caseDataAction.getCaseId());
        result.setEnv(caseDataAction.getEnv());
        result.setCategory(caseDataAction.getCategory());
        result.setName(caseDataAction.getName());
        result.setParamName(caseDataAction.getName());
        result.setType(caseDataAction.getType());
        result.setParamType(caseDataAction.getType());
        //设置输入、输出参数
        List<CasePreActionParamVO> children = new ArrayList<>();
        children.addAll(parseActionParam(caseDataAction, caseDataAction.getInputParam(), 1));
        children.addAll(parseActionParam(caseDataAction, caseDataAction.getOutputParam(), 2));
        result.setChildren(children);
        return result;
    }

    private List<CasePreActionParamVO> parseActionParam(CaseDataAction caseAction, String content, Integer type) {
        if (StringUtils.isEmpty(content)) {
            return Collections.emptyList();
        }
        List<CasePreActionParamVO> result = new ArrayList<>();
        List<CaseActionParamDTO> paramDTOList = JSON.parseArray(content, CaseActionParamDTO.class);
        if (CollectionUtils.isNotEmpty(paramDTOList)) {
            paramDTOList.forEach(paramDTO ->
                result.add(CasePreActionParamVO.builder()
                        .uniKey(HTestAutoUtils.getUUIDPrefix())
                        .id(caseAction.getId())
                        .actionKey(caseAction.getActionKey())
                        .name(caseAction.getName())
                        .paramName(paramDTO.getParamName())
                        .paramType(type)
                        .paramValue(paramDTO.getParamValue())
                        .build())
            );
        }
        return result;
    }
    public void deleteByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        Condition<CaseDataAction> condition = new Condition<>(CaseDataAction.class);
        condition.and().andIn(CaseDataAction::getCaseId, caseIds);
        caseDataActionMapper.delete(condition);
//        caseDataAssertMapper.deleteByCaseIds(caseIds);
    }

    /**
     * 获取Mock类型动作的datasourceName
     */
    private String getMockDatasourceName(CaseDataAction caseDataAction) {
        String inputParamStr = caseDataAction.getInputParam();
        if (StringUtils.isEmpty(inputParamStr)) {
            return null;
        }
        try {
            List<CaseActionParamDTO> inputParam = JSONArray.parseArray(inputParamStr, CaseActionParamDTO.class);
            if (CollectionUtils.isNotEmpty(inputParam)) {
                CaseActionParamDTO caseActionParamDTO = inputParam.get(0);
                return caseActionParamDTO != null ? caseActionParamDTO.getParamName() : null;
            }
        } catch (Exception e) {
            // 日志可选：logger.warn("解析Mock动作inputParam异常", e);
            return null;
        }
        return null;
    }
}
