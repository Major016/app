package cn.caijiajia.htestauto.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseRunLogBaseVO {

    private Long id;

    private Integer runStatus;

    /** 用例类型
     * @see cn.caijiajia.htestauto.dto.enums.CaseTypeEnum
     * */
    private Integer caseType;

    private List<SubCaseRunLogBaseVO> children = new ArrayList<>();
}
