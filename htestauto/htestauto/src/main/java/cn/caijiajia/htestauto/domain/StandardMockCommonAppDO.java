package cn.caijiajia.htestauto.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class StandardMockCommonAppDO extends StandardMockApplication {

    /**
     * 接口列表
     */
    List<StandardMockCommonInterfaceDO> standardMockInterfaces;
}