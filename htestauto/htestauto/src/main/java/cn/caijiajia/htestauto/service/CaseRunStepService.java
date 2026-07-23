package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.common.vo.CaseRunStepVO;
import cn.caijiajia.htestauto.domain.CaseRunStep;
import cn.caijiajia.htestauto.dto.enums.RunStepEnum;
import cn.caijiajia.htestauto.mapper.CaseRunStepMapper;
import cn.caijiajia.htestauto.utils.DateTimeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Service
public class CaseRunStepService {

    @Resource
    private CaseRunStepMapper caseRunStepMapper;

    /** 根据执行记录ID查询所有执行步骤信息 */
    public List<CaseRunStepVO> getByRunLogId(Long runLogId) {
        List<CaseRunStepVO> result = new ArrayList<>();
        Condition<CaseRunStep> condition = new Condition<>(CaseRunStep.class);
        condition.and().andEqual(CaseRunStep::getRunLogId, runLogId);
        //列表按id降序排
        List<CaseRunStep> runStepList = caseRunStepMapper.findAllByCondition(condition);
        //当key相同时返回新值
        Map<Integer, CaseRunStep> map = runStepList.stream().collect(Collectors.toMap(CaseRunStep::getType, Function.identity(),(k1,k2)->k2));
        List<RunStepEnum> stepEnumList = RunStepEnum.getAllType();
        stepEnumList.forEach(runStepEnum -> {
            CaseRunStepVO caseRunStepVO = new CaseRunStepVO();
            CaseRunStep step = map.get(runStepEnum.getCode());
            if (map.containsKey(runStepEnum.getCode())) {
                BeanUtils.copyProperties(step, caseRunStepVO);
            }
            if (step != null) {
                caseRunStepVO.setRunStart(DateTimeUtils.formatTimeStampToDatetime(step.getRunStart()));
                caseRunStepVO.setRunEnd(DateTimeUtils.formatTimeStampToDatetime(step.getRunEnd()));
            }
            caseRunStepVO.setType(runStepEnum.getCode());
            caseRunStepVO.setTypeName(runStepEnum.getName());
            result.add(caseRunStepVO);
        });
        return result;
    }
}
