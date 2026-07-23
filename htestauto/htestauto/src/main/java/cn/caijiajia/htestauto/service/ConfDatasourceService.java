package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.AddDatasourceReq;
import cn.caijiajia.htestauto.common.req.QueryConfDatasourceReq;
import cn.caijiajia.htestauto.common.vo.ConfDatasourceVO;
import cn.caijiajia.htestauto.common.vo.DatasourceConnectVO;
import cn.caijiajia.htestauto.domain.ConfDatasource;
import cn.caijiajia.htestauto.domain.ConfDatasourceConnect;
import cn.caijiajia.htestauto.dto.enums.StatusEnum;
import cn.caijiajia.htestauto.mapper.ConfDatasourceMapper;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@Service
public class ConfDatasourceService {

    @Resource
    private ConfDatasourceMapper confDatasourceMapper;

    @Resource
    private ConfDatasourceConnectService confDatasourceConnectService;

    /** 获取数据源详情，包含其中的连接信息 */
    public ConfDatasourceVO getDatasourceDetail(Long id) {
        ConfDatasourceVO result = new ConfDatasourceVO();

        ConfDatasource confDatasource = this.getById(id);
        BeanUtils.copyProperties(confDatasource, result);
        List<ConfDatasourceConnect> connects = confDatasourceConnectService.getAllByDatasourceId(id);
        List<DatasourceConnectVO> connectVOList = connects.stream().map(confDatasourceConnect -> {
            DatasourceConnectVO datasourceConnectVO = new DatasourceConnectVO();
            BeanUtils.copyProperties(confDatasourceConnect, datasourceConnectVO);
            return datasourceConnectVO;
        }).collect(Collectors.toList());
        result.setConnectList(connectVOList);
        return result;
    }

    /** 新增数据源基本信息 */
    public Long saveConfDatasource(AddDatasourceReq req) {
        ConfDatasource confDatasource = new ConfDatasource();
        BeanUtils.copyProperties(req, confDatasource);
        confDatasource.setStatus(StatusEnum.VALID.getCode());
        confDatasource.setCreatedBy(ParameterThreadLocal.getName());
        confDatasource.setUpdatedBy(ParameterThreadLocal.getName());
        confDatasourceMapper.save(confDatasource);
        return confDatasource.getId();
    }

    /** 修改数据源基本信息 */
    public void updateConfDatasource(Long id, AddDatasourceReq req) {
        ConfDatasource confDatasource = new ConfDatasource();
        BeanUtils.copyProperties(req, confDatasource);
        confDatasource.setId(id);
        confDatasource.setUpdatedBy(ParameterThreadLocal.getName());
        confDatasourceMapper.updateByPrimaryKey(confDatasource);
    }

    public ConfDatasource getById(Long id) {
        return confDatasourceMapper.findByPrimaryKey(id);
    }

    public List<ConfDatasource> getByIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        Condition<ConfDatasource> condition = new Condition<>(ConfDatasource.class);
        condition.and().andIn(ConfDatasource::getId, ids);
        return confDatasourceMapper.findAllByCondition(condition);
    }

    /** 查询数据源列表 */
    public List<ConfDatasource> queryConfDatasource(QueryConfDatasourceReq req) {
        Condition<ConfDatasource> condition = new Condition<>(ConfDatasource.class);
        if (StringUtils.isNotEmpty(req.getName())) {
            condition.and().andLike(ConfDatasource::getName, "%" + req.getName() + "%");
        }
        if (StringUtils.isNotEmpty(req.getApp())) {
            condition.and().andEqual(ConfDatasource::getApp, req.getApp());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(ConfDatasource::getStatus, req.getStatusList());
        }
        if (CollectionUtils.isNotEmpty(req.getTypeList())) {
            condition.and().andIn(ConfDatasource::getType, req.getTypeList());
        }
        if (StringUtils.isNotEmpty(req.getCreateUser())) {
            condition.and().andEqual(ConfDatasource::getCreatedBy, req.getCreateUser());
        }
        if (StringUtils.isNotEmpty(req.getUpdateUser())) {
            condition.and().andEqual(ConfDatasource::getUpdatedBy, req.getUpdateUser());
        }
        Hints<ConfDatasource> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC);
        return confDatasourceMapper.findAllByConditionHints(condition, hints);
    }
}
