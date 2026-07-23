package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestauto.dto.EntryParamVO;
import cn.caijiajia.htestauto.dto.enums.EntryParamTypeEnum;
import cn.caijiajia.htestengine.domain.EntryInfo;
import cn.caijiajia.htestengine.domain.EntryInfoParam;
import cn.caijiajia.htestengine.dto.EntryEnvValueDTO;
import cn.caijiajia.htestengine.mapper.EntryInfoMapper;
import cn.caijiajia.htestengine.mapper.EntryInfoParamMapper;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/1/23
 */
@Service
public class EntryInfoService {

    @Resource
    private EntryInfoParamMapper entryInfoParamMapper;

    @Resource
    private EntryInfoMapper entryInfoMapper;

    /** 根据ID查询请求入口基本信息 */
    public EntryInfo getById(Long id) {
        return entryInfoMapper.findByPrimaryKey(id);
    }

    /** 获取请求详情，以及对应环境的参数值
     * @param entryId 请求入口ID
     * @param env     环境，DEV/SIT/PRE/PROD
     * */
    public List<EntryParamVO> getEntryAllParam(Long entryId, String env) {
        List<EntryParamVO> result = new ArrayList<>(32);
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        List<EntryInfoParam> paramDOS = entryInfoParamMapper.findAllByCondition(condition);
        paramDOS.forEach(paramDO -> {
            if (paramDO.getParameterized().equals(1)) {
                EntryParamVO entryParamVO = new EntryParamVO();
                entryParamVO.setEntryId(entryId);
                entryParamVO.setType(paramDO.getType());
                entryParamVO.setName(paramDO.getName());
                entryParamVO.setParameterized(paramDO.getParameterized());
                result.add(entryParamVO);
            } else {
                List<EntryEnvValueDTO> envValueDTOList = JSON.parseArray(paramDO.getValue(), EntryEnvValueDTO.class);
                if (CollectionUtils.isNotEmpty(envValueDTOList)) {
                    List<EntryEnvValueDTO> targetValueList = envValueDTOList.stream()
                            .filter(valueDTO -> env.equals(valueDTO.getEnv()))
                            .collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(targetValueList)) {
                        EntryEnvValueDTO target = targetValueList.get(0);
                        EntryParamVO entryParamVO = new EntryParamVO();
                        entryParamVO.setEntryId(entryId);
                        entryParamVO.setType(paramDO.getType());
                        entryParamVO.setName(paramDO.getName());
                        entryParamVO.setValue(target.getValue());
                        entryParamVO.setParameterized(paramDO.getParameterized());
                        result.add(entryParamVO);
                    }
                } else {
                    EntryParamVO entryParamVO = new EntryParamVO();
                    entryParamVO.setEntryId(entryId);
                    entryParamVO.setType(paramDO.getType());
                    entryParamVO.setName(paramDO.getName());
                    entryParamVO.setParameterized(paramDO.getParameterized());
                    result.add(entryParamVO);
                }
            }
        });
        return result;
    }

    /** 获取请求入口中，非参数化的参数列表
     * @param entryId 请求入口ID
     * @param env     环境，DEV/SIT/PRE/PROD
     * */
    public List<EntryParamVO> getEntryConstantReqParam(Long entryId, String env) {
        List<EntryParamVO> result = new ArrayList<>(32);
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        condition.and().andEqual(EntryInfoParam::getParameterized, 0);
        condition.and().andIn(EntryInfoParam::getType, EntryParamTypeEnum.reqTypes());
        List<EntryInfoParam> paramDOS = entryInfoParamMapper.findAllByCondition(condition);
        paramDOS.forEach(paramDO -> {
            List<EntryEnvValueDTO> envValueDTOList = JSON.parseArray(paramDO.getValue(), EntryEnvValueDTO.class);
            List<EntryEnvValueDTO> targetValueList=new ArrayList<>();
            if(CollectionUtils.isNotEmpty(envValueDTOList)){
                targetValueList = envValueDTOList.stream()
                        .filter(valueDTO -> env.equals(valueDTO.getEnv()))
                        .collect(Collectors.toList());
            }
            if (CollectionUtils.isNotEmpty(targetValueList)) {
                EntryEnvValueDTO target = targetValueList.get(0);
                EntryParamVO entryParamVO = new EntryParamVO();
                entryParamVO.setEntryId(entryId);
                entryParamVO.setType(paramDO.getType());
                entryParamVO.setName(paramDO.getName());
                entryParamVO.setValue(target.getValue());
                entryParamVO.setParameterized(paramDO.getParameterized());
                entryParamVO.setParamKey(paramDO.getParamKey());
                result.add(entryParamVO);
            }
        });
        return result;
    }
}
