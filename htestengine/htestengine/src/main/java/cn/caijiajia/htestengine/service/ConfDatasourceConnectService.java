package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestengine.domain.ConfDatasourceConnect;
import cn.caijiajia.htestengine.mapper.ConfDatasourceConnectMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/2/2
 */
@Service
public class ConfDatasourceConnectService {

    @Resource
    private ConfDatasourceConnectMapper confDatasourceConnectMapper;

    public ConfDatasourceConnect getConnectInfo(Long datasourceId, String env) {
        Condition<ConfDatasourceConnect> condition = new Condition<>(ConfDatasourceConnect.class);
        condition.and().andEqual(ConfDatasourceConnect::getDatasourceId, datasourceId);
        condition.and().andEqual(ConfDatasourceConnect::getEnv, env);
        return confDatasourceConnectMapper.findOne(condition);
    }
}
