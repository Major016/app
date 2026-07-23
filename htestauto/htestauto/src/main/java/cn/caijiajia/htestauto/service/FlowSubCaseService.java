package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.htestauto.domain.FlowSubCase;
import cn.caijiajia.htestauto.mapper.FlowSubCaseMapper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Service
public class FlowSubCaseService {

    @Resource
    private FlowSubCaseMapper flowSubCaseMapper;

    /** 根据流程用例ID查询其中的子用例 */
    public List<FlowSubCase> getByCaseId(Long caseId) {
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andEqual(FlowSubCase::getCaseId, caseId);
        Hints<FlowSubCase> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return flowSubCaseMapper.findAllByConditionHints(condition, hints);
    }

    /**
     * 查询除去传入的子用例外的其他子用例信息
     * @param caseId
     * @param subCaseIds
     * @return
     */
    public List<FlowSubCase> getSubCaseExceptCurSubByCaseId(Long caseId,List<Long> subCaseIds) {
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andEqual(FlowSubCase::getCaseId, caseId);
        condition.and().andNotIn(FlowSubCase::getSubCaseId,subCaseIds);
        Hints<FlowSubCase> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return flowSubCaseMapper.findAllByConditionHints(condition, hints);
    }

    /** 获取子用例前面的所有子用例 */
    public List<FlowSubCase> getPreSubCase(Long subCaseId) {
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andEqual(FlowSubCase::getSubCaseId, subCaseId);
        FlowSubCase flowSubCase = flowSubCaseMapper.findOne(condition);
        if(flowSubCase==null){
            return Collections.emptyList();
        }
        Condition<FlowSubCase> condition2 = new Condition<>(FlowSubCase.class);
        condition2.and().andEqual(FlowSubCase::getCaseId, flowSubCase.getCaseId());
        condition2.and().andLessThan(FlowSubCase::getSort, flowSubCase.getSort());
        Hints<FlowSubCase> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);
        return flowSubCaseMapper.findAllByConditionHints(condition2, hints);
    }

    public FlowSubCase getFlowSubCase(Long subCaseId) {
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andEqual(FlowSubCase::getSubCaseId, subCaseId);
        FlowSubCase flowSubCase = flowSubCaseMapper.findOne(condition);
        return flowSubCase;
    }

    public List<FlowSubCase> getFlowSubCases(List<Long> subCaseIds) {
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andIn(FlowSubCase::getSubCaseId, subCaseIds);
        return flowSubCaseMapper.findAllByCondition(condition);

    }

    /** 保存流程用例中的子用例 */
    public void save(List<FlowSubCase> subCaseList) {
        if (CollectionUtils.isEmpty(subCaseList)) {
            return;
        }
        int i=1;
        for (FlowSubCase flowSubCase : subCaseList) {
            flowSubCase.setSort(i++);
            flowSubCaseMapper.save(flowSubCase);
        }
    }

    /** 删除流程用例中的子用例 */
    public void deleteSubCase(Long caseId, List<Long> subCaseIds) {
        if (caseId == null || CollectionUtils.isEmpty(subCaseIds)) {
            return;
        }
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andEqual(FlowSubCase::getCaseId, caseId);
        condition.and().andIn(FlowSubCase::getSubCaseId, subCaseIds);
        flowSubCaseMapper.delete(condition);
    }

    /** 追加子用例 */
    public void appendSubCase(Long caseId, Long subCaseId) {
        Integer maxSort = flowSubCaseMapper.getMaxSort(caseId);
        maxSort = maxSort == null ? 0 : maxSort;
        FlowSubCase flowSubCase = new FlowSubCase();
        flowSubCase.setCaseId(caseId);
        flowSubCase.setSubCaseId(subCaseId);
        flowSubCase.setSort(maxSort + 1);
        flowSubCaseMapper.save(flowSubCase);
    }

    /** 所有子用例重新排序 */
    public void updateSort(Long caseId, List<Long> subCaseIds) {
        if (caseId == null || CollectionUtils.isEmpty(subCaseIds)) {
            return;
        }

        int sort = getMinSort(caseId, subCaseIds);
        for (Long subCaseId : subCaseIds) {
            FlowSubCase flowSubCase = new FlowSubCase();
            flowSubCase.setCaseId(caseId);
            flowSubCase.setSubCaseId(subCaseId);
            flowSubCase.setSort(sort);
            flowSubCaseMapper.updateSort(flowSubCase);
            sort += 1;
        }
    }

    /** 返回指定子用例集合的最小sort */
    private Integer getMinSort(Long caseId, List<Long> subCaseIds) {
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andEqual(FlowSubCase::getCaseId, caseId);
        condition.and().andIn(FlowSubCase::getSubCaseId, subCaseIds);

        Hints<FlowSubCase> hints = new Hints<>();
        hints.addSort("sort", Direction.ASC);

        List<FlowSubCase> flowSubCases = flowSubCaseMapper.findAllByConditionHints(condition, hints);
        return flowSubCases.get(0).getSort();
    }

    /**
     * 根据流程用例ID集合，批量删除
     * @param caseIds
     */
    public void deleteByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return;
        }
//        flowSubCaseMapper.deleteByCaseIds(caseIds);
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andIn(FlowSubCase::getCaseId, caseIds);
        flowSubCaseMapper.delete(condition);
    }

    /**
     * 根据流程用例ID集合，查询用例集合
     * @param caseIds
     */
    public List<FlowSubCase> getByCaseIds(List<Long> caseIds) {
        if (CollectionUtils.isEmpty(caseIds)) {
            return null;
        }
        Condition<FlowSubCase> condition = new Condition<>(FlowSubCase.class);
        condition.and().andIn(FlowSubCase::getCaseId, caseIds);
        return flowSubCaseMapper.findAllByCondition(condition);
    }
}
