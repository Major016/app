package cn.caijiajia.htestauto.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.htestauto.common.req.AddDatasourceParamReq;
import cn.caijiajia.htestauto.domain.ConfDatasource;
import cn.caijiajia.htestauto.domain.ConfDatasourceConnect;
import cn.caijiajia.htestauto.exception.HTestAutoException;
import cn.caijiajia.htestauto.mapper.ConfDatasourceConnectMapper;
import cn.caijiajia.htestauto.utils.EncryptUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/6
 */
@Service
public class ConfDatasourceConnectService {

    @Resource
    private ConfDatasourceConnectMapper confDatasourceConnectMapper;

    public ConfDatasourceConnect getByDatasourceId(Long datasourceId, String env) {
        Condition<ConfDatasourceConnect> condition = new Condition<>(AddDatasourceParamReq.class);
        condition.and().andEqual(ConfDatasourceConnect::getDatasourceId, datasourceId);
        condition.and().andEqual(ConfDatasourceConnect::getEnv, env);
        return confDatasourceConnectMapper.findOne(condition);
    }

    public List<ConfDatasourceConnect> getAllByDatasourceId(Long datasourceId) {
        Condition<ConfDatasourceConnect> condition = new Condition<>(AddDatasourceParamReq.class);
        condition.and().andEqual(ConfDatasourceConnect::getDatasourceId, datasourceId);
        return confDatasourceConnectMapper.findAllByCondition(condition);
    }

    /** 新增连接信息 */
    public Long addConnectInfo(AddDatasourceParamReq req) {
        ConfDatasourceConnect confDatasourceConnect = this.getByDatasourceId(req.getDatasourceId(), req.getEnv());
        if (confDatasourceConnect != null) {
            throw new HTestAutoException("已存在该环境的连接信息，请勿重复添加");
        }
        ConfDatasourceConnect connect = new ConfDatasourceConnect();
        connect.setDatasourceId(req.getDatasourceId());
        connect.setUrl(req.getUrl());
        connect.setUsername(req.getUsername());
        connect.setEnv(req.getEnv());
        connect.setPassword(EncryptUtils.aesEncrypt(req.getPassword()));
        connect.setCreatedBy(ParameterThreadLocal.getName());
        connect.setUpdatedBy(ParameterThreadLocal.getName());
        confDatasourceConnectMapper.save(connect);
        return connect.getId();
    }

    /** 修改连接信息 */
    public void updateConnectInfo(Long id, AddDatasourceParamReq req) {
        ConfDatasourceConnect connect = new ConfDatasourceConnect();
        connect.setId(id);
        connect.setUrl(req.getUrl());
        connect.setUsername(req.getUsername());
        connect.setEnv(req.getEnv());
        if (StringUtils.isNotEmpty(req.getPassword())) {
            connect.setPassword(EncryptUtils.aesEncrypt(req.getPassword()));
        }
        connect.setUpdatedBy(ParameterThreadLocal.getName());
        confDatasourceConnectMapper.updateByPrimaryKey(connect);
    }

    /** 删除连接信息 */
    public void deleteConnectInfo(Long id) {
        confDatasourceConnectMapper.deleteByPrimaryKey(id);
    }

}
