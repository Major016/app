package cn.caijiajia.htestauto.common.vo;

import cn.caijiajia.htestauto.domain.CaseInfoDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 用例和执行集关联信息VO
 * @author chenjincheng
 * @date 2025/10/21
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CaseAndCaseSetInfoVO extends CaseInfoDO {

    /** 是否关联执行集 */
    private String isRelatedCaseSet;

    /** 关联的执行集ID（从数据库查询返回的字符串，需要转换为List） */
    private String caseSetIds;

    /** 关联的执行集名称（从数据库查询返回的字符串，需要转换为List） */
    private String caseSetNames;
}
