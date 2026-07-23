package cn.caijiajia.htestauto.service.parse;

import cn.caijiajia.htestauto.dto.ValueDetailResultDTO;
import cn.caijiajia.htestauto.dto.enums.ValueDetailTypeEnum;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/**
 * @author chenxiao
 * @date 2024/1/31
 * 常量解析器
 */
@Component
public class ConstantValueParse extends AbstractParamParse implements InitializingBean {

    @Override
    public String doParse(Long sceneId, ValueDetailResultDTO valueDetailResultDTO) {
        return valueDetailResultDTO.getName();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        paramParseFactory.register(ValueDetailTypeEnum.CONSTANT.getCode(), this);
    }
}
