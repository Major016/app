package cn.caijiajia.htestengine.service;

import cn.caijiajia.htestengine.domain.ConfDatasource;
import cn.caijiajia.htestengine.mapper.ConfDatasourceMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chenxiao
 * @date 2024/2/2
 */
@Service
public class ConfDatasourceService {

    @Resource
    private ConfDatasourceMapper confDatasourceMapper;

    public ConfDatasource getById(Long id) {
        return confDatasourceMapper.findByPrimaryKey(id);
    }
}
