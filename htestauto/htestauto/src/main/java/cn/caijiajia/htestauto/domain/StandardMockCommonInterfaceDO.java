package cn.caijiajia.htestauto.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class StandardMockCommonInterfaceDO extends StandardMockInterface {

    /**
     * 场景列表
     */
    List<StandardMockScene> standardMockScenes;
}