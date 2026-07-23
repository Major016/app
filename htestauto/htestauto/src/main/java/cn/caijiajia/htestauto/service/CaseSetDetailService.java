package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.common.req.QueryTaskCaseReq;
import cn.caijiajia.htestauto.domain.CaseInfoDO;
import cn.caijiajia.htestauto.domain.CaseSetDetail;
import cn.caijiajia.htestauto.domain.CaseSetDetailCaseInfoDo;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseSetDetailMapper;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@Service
public class CaseSetDetailService {

    @Resource
    private CaseSetDetailMapper caseSetDetailMapper;

    /** 查询执行集下的所有用例 */
    public List<CaseSetDetail> getByCaseSetId(Long caseSetId) {
        Condition<CaseSetDetail> condition = new Condition<>(CaseSetDetail.class);
        condition.and().andEqual(CaseSetDetail::getCaseSetId, caseSetId);
        return caseSetDetailMapper.findAllByCondition(condition);
    }

    /** 批量关联用例 */
    public void attachCase(Long caseSetId, List<Long> caseIds) {
        if (caseSetId == null || CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        //避免重复添加
        Condition<CaseSetDetail> condition = new Condition<>(CaseSetDetail.class);
        condition.and().andEqual(CaseSetDetail::getCaseSetId, caseSetId);
        List<CaseSetDetail> caseSetDetails = caseSetDetailMapper.findAllByCondition(condition);
        Set<Long> originCaseIds = caseSetDetails.stream().map(CaseSetDetail::getCaseId).collect(Collectors.toSet());

        List<Long> needAddCaseIds = caseIds.stream().filter(caseId -> !originCaseIds.contains(caseId)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(needAddCaseIds)) {
            return;
        }
        needAddCaseIds.forEach(caseId -> caseSetDetailMapper.save(CaseSetDetail
                .builder()
                .caseSetId(caseSetId)
                .caseId(caseId)
                .build())
        );
    }

    /** 批量删除用例关联 */
    public void unAttachCase(Long caseSetId, List<Long> caseIds) {
        if (caseSetId == null || CollectionUtils.isEmpty(caseIds)) {
            return;
        }
        Condition<CaseSetDetail> condition = new Condition<>(CaseSetDetail.class);
        condition.and().andEqual(CaseSetDetail::getCaseSetId, caseSetId);
        condition.and().andIn(CaseSetDetail::getCaseId, caseIds);
        caseSetDetailMapper.delete(condition);
    }

    /** 查询执行集下的用例列表 */
    public List<CaseSetDetailCaseInfoDo> querySetCaseList(Long caseSetId, QueryTaskCaseReq req) {
        return caseSetDetailMapper.querySetCaseList(caseSetId, req);
    }

    public void editCaseSetDetailCaseEnable(Long caseSetDetailId) {
        if (caseSetDetailId == null) {
            throw new HTestAutoException("ID不能为空！");
        }
        Condition<CaseSetDetail> condition = new Condition<>(CaseSetDetail.class);
        condition.and().andEqual(CaseSetDetail::getId, caseSetDetailId);
        CaseSetDetail caseSetDetails = caseSetDetailMapper.findOne(condition);
        if (caseSetDetails == null) {
            throw new HTestAutoException("用例不存在！");
        }
        caseSetDetails.setEnable(caseSetDetails.getEnable() == 1 ? 0 : 1);
        caseSetDetailMapper.updateByPrimaryKey(caseSetDetails);
    }

    public void batchEditCaseSwitch(List<Long> caseRelationIds) {
        if (CollectionUtils.isEmpty(caseRelationIds)) {
            throw new  HTestAutoException("请选择用例！");
        }
        for (Long caseRelationId: caseRelationIds) {
            this.editCaseSetDetailCaseEnable(caseRelationId);
        }
    }
}
