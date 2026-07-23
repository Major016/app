package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.AddEntryParamReq;
import cn.caijiajia.htestauto.common.req.AddEntryReq;
import cn.caijiajia.htestauto.common.req.QueryEntryInfoReq;
import cn.caijiajia.htestauto.common.vo.EntryInfoParamVO;
import cn.caijiajia.htestauto.common.vo.EntryParamVO;
import cn.caijiajia.htestauto.common.vo.EntryParamValue;
import cn.caijiajia.htestauto.domain.CaseData;
import cn.caijiajia.htestauto.domain.EntryInfo;
import cn.caijiajia.htestauto.domain.EntryInfoParam;
import cn.caijiajia.htestauto.dto.enums.StatusEnum;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.CaseDataMapper;
import cn.caijiajia.htestauto.mapper.EntryInfoMapper;
import cn.caijiajia.htestauto.mapper.EntryInfoParamMapper;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Service
public class EntryInfoService {

    @Resource
    private EntryInfoMapper entryInfoMapper;

    @Resource
    private EntryInfoParamMapper entryInfoParamMapper;

    @Resource
    private CaseDataMapper caseDataMapper;

    public EntryInfo getById(Long id) {
        return entryInfoMapper.findByPrimaryKey(id);
    }

    /** 查询请求入口信息 */
    public List<EntryInfo> query(QueryEntryInfoReq req) {
        Condition<EntryInfo> condition = new Condition<>(EntryInfo.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(EntryInfo::getName, "%" + req.getName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getApp())) {
            condition.and().andEqual(EntryInfo::getApp, req.getApp());
        }
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(EntryInfo::getType, req.getTypeList());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(EntryInfo::getStatus, req.getStatusList());
        }
        if (StringUtils.isNotEmpty(req.getCreateUser())) {
            condition.and().andEqual(EntryInfo::getCreatedBy, req.getCreateUser());
        }
        if (StringUtils.isNotEmpty(req.getUpdatedBy())) {
            condition.and().andEqual(EntryInfo::getUpdatedBy, req.getUpdatedBy());
        }
        Hints<EntryInfo> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        return entryInfoMapper.findAllByConditionHints(condition, hints);
    }

    /** 查询请求入口信息，包含其中的参数列表 */
    public EntryInfoParamVO getEntryInfoWithParam(Long entryId) {
        EntryInfoParamVO result = new EntryInfoParamVO();
        EntryInfo entryInfo = this.getById(entryId);
        if (entryInfo == null) {
            return result;
        }
        BeanUtils.copyProperties(entryInfo, result);
        Condition<EntryInfoParam> condition = new Condition<>(EntryInfoParam.class);
        condition.and().andEqual(EntryInfoParam::getEntryId, entryId);
        List<EntryInfoParam> paramList = entryInfoParamMapper.findAllByCondition(condition);

        List<EntryParamVO> params = new ArrayList<>(paramList.size());

        if (CollectionUtils.isNotEmpty(paramList)) {
            paramList.forEach(entryInfoParam -> {
                EntryParamVO entryParamVO = new EntryParamVO();
                entryParamVO.setId(entryInfoParam.getId());
                entryParamVO.setName(entryInfoParam.getName());
                entryParamVO.setType(entryInfoParam.getType());
                entryParamVO.setDescription(entryInfoParam.getDescription());
                entryParamVO.setParameterized(entryInfoParam.getParameterized());
                String value = entryInfoParam.getValue();
                if (StringUtils.isNotEmpty(value)) {
                    List<EntryParamValue> paramValues = JSON.parseArray(value, EntryParamValue.class);
                    entryParamVO.setEnvValues(paramValues);
                }
                params.add(entryParamVO);
            });
        }
        result.setParams(params);
        return result;
    }

    public Long save(AddEntryReq req) {
        EntryInfo entryInfo = new EntryInfo();
        BeanUtils.copyProperties(req, entryInfo);
        entryInfo.setCreatedBy(ParameterThreadLocal.getName());
        entryInfo.setUpdatedBy(ParameterThreadLocal.getName());
        entryInfoMapper.save(entryInfo);
        return entryInfo.getId();
    }

    public Long update(Long id, AddEntryReq req) {
        EntryInfo entryInfo = new EntryInfo();
        entryInfo.setId(id);
        BeanUtils.copyProperties(req, entryInfo);
        entryInfo.setUpdatedBy(ParameterThreadLocal.getName());
        entryInfoMapper.updateByPrimaryKey(entryInfo);
        return entryInfo.getId();
    }

    /** 入口中新增参数 */
    public Long saveEntryParam(AddEntryParamReq req) {
        EntryInfoParam entryInfoParam = new EntryInfoParam();
        BeanUtils.copyProperties(req, entryInfoParam);
        if (CollectionUtils.isNotEmpty(req.getEnvValues())) {
            entryInfoParam.setValue(JSON.toJSONString(req.getEnvValues()));
        }
        //生成唯一key
        String paramKey = EncryptUtils.geneEntryParamKey(req.getEntryId(), req.getName(), req.getParameterized(), req.getType());
        entryInfoParam.setParamKey(paramKey);
        entryInfoParam.setCreatedBy(ParameterThreadLocal.getName());
        entryInfoParam.setUpdatedBy(ParameterThreadLocal.getName());
        entryInfoParamMapper.save(entryInfoParam);
        return entryInfoParam.getId();
    }

    /** 编辑入口中参数 */
    public Long updateEntryParam(Long id, AddEntryParamReq req) {
        EntryInfoParam entryInfoParam = new EntryInfoParam();
        BeanUtils.copyProperties(req, entryInfoParam);
        if (CollectionUtils.isNotEmpty(req.getEnvValues())) {
            entryInfoParam.setValue(JSON.toJSONString(req.getEnvValues()));
        } else {
            entryInfoParam.setValue("");
        }
        entryInfoParam.setId(id);
        entryInfoParam.setUpdatedBy(ParameterThreadLocal.getName());
        entryInfoParamMapper.updateByPrimaryKey(entryInfoParam);
        return entryInfoParam.getId();
    }

    /** 删除入口中参数 */
    public Long deleteEntryParam(Long id) {
        EntryInfoParam entryInfoParam = entryInfoParamMapper.findByPrimaryKey(id);

        if (StringUtils.isNotEmpty(entryInfoParam.getParamKey())) {
            Condition<CaseData> condition = new Condition<>(CaseData.class);
            condition.and().andEqual(CaseData::getParamKey, entryInfoParam.getParamKey());
            CaseData caseData = caseDataMapper.findOne(condition);
            if (caseData != null) {
                throw new HTestAutoException("该参数已在用例中使用，不允许删除");
            }
        }
        entryInfoParamMapper.deleteByPrimaryKey(id);
        return id;
    }
}
