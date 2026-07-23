package cn.caijiajia.htestengine.dto;

import cn.caijiajia.htestauto.dto.api.ApiInfo;
import cn.caijiajia.htestauto.dto.api.def.ApiDefinition;
import cn.caijiajia.htestengine.domain.CaseDataAssert;
import cn.caijiajia.htestengine.domain.TestEntity;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/23
 */
@Data
public class PreHandleResultDTO {

    /** 接口基本信息 */
    private ApiDefinition apiDefinition;

    /** 模板基本信息 */
    private TestEntity testEntity;

    /** 传值和检查点 */
    private List<CaseDataAssert> passAndAssertList = Collections.emptyList();

    /**
     * 用例所属实体类型
     * @see cn.caijiajia.htestauto.dto.enums.EntityTypeEnum
     */
    private Integer caseEntityType;

    /**
     * 用例入口ID
     */
    private Long entryId;
}
