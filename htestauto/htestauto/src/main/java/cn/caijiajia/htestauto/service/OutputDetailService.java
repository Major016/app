package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.domain.RunLogOutputDetail;
import cn.caijiajia.htestauto.mapper.RunLogOutputDetailMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/11/19 10:26
 **/
@Service
@Slf4j
public class OutputDetailService {

    @Resource
    private RunLogOutputDetailMapper runLogOutputDetailMapper;

    @Resource
    private RunLogDetailService runLogDetailService;


    public List<RunLogOutputDetail> getOutputList(Long runLogDetailId) {
        if(runLogDetailId==null){
            return null;
        }
        Condition<RunLogOutputDetail> condition=new Condition<>(RunLogOutputDetail.class);
        condition.and().andEqual(RunLogOutputDetail::getRunLogDetailId,runLogDetailId);
        return runLogOutputDetailMapper.findAllByCondition(condition);
    }

    public List<RunLogOutputDetail> getOutputList(Long runLogId,Long relationId) {
        if(runLogId==null||relationId==null){
            return null;
        }
        Condition<RunLogOutputDetail> condition=new Condition<>(RunLogOutputDetail.class);
        condition.and().andEqual(RunLogOutputDetail::getRunLogId,runLogId);
        condition.and().andEqual(RunLogOutputDetail::getRelationId,relationId);
        return runLogOutputDetailMapper.findAllByCondition(condition);
    }

}
