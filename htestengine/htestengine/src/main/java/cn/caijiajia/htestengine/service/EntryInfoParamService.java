package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.dto.EntryParamVO;
import cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum;
import cn.caijiajia.htestengine.domain.EntryInfoParam;
import cn.caijiajia.htestengine.mapper.EntryInfoParamMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/15
 */
@Service
public class EntryInfoParamService {

    @Resource
    private EntryInfoParamMapper entryInfoParamMapper;

    public List<EntryParamVO> getRespHeaderParams(Long entryId) {
        List<EntryParamVO> result = new ArrayList<>(8);
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        condition.and().andEqual(EntryInfoParam::getParameterized, 0);
        condition.and().andEqual(EntryInfoParam::getType, EntryParamTypeEnum.RSP_HEADER.getName());
        List<EntryInfoParam> paramList = entryInfoParamMapper.findAllByCondition(condition);
        paramList.forEach(entryInfoParam -> {
            EntryParamVO entryParamVO = EntryParamVO.builder()
                    .entryId(entryId)
                    .parameterized(entryInfoParam.getParameterized())
                    .name(entryInfoParam.getName())
                    .description(entryInfoParam.getDescription())
                    .type(entryInfoParam.getType())
                    .paramKey(entryInfoParam.getParamKey())
                    .build();
            result.add(entryParamVO);
        });
        return result;
    }

}
