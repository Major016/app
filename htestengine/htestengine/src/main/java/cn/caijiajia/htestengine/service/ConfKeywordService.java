package cn.caijiajia.htestengine.service;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.htestengine.domain.ConfKeyword;
import cn.caijiajia.htestengine.mapper.ConfKeywordMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/8/29 11:42
 */
@Service
public class ConfKeywordService {

    @Resource
    private ConfKeywordMapper confKeywordMapper;

    public ConfKeyword getKeywordByCondition(String name, Integer type, String engine) {
        Condition<ConfKeyword> condition = new Condition<>(ConfKeyword.class);
        if (type != null) {
            condition.and().andEqual(ConfKeyword::getType, type);
        }
        if (StringUtils.isNotEmpty(engine)) {
            condition.and().andEqual(ConfKeyword::getEngine, engine);
        }
        if (StringUtils.isNotEmpty(name)) {
            condition.and().andEqual(ConfKeyword::getName, name);
        }
        return confKeywordMapper.findOne(condition);
    }

}
