package cn.caijiajia.htestauto.domain;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/3/14 11:44
 */
@Data
public class CaseInfoSortDO extends CaseInfoDO{

    /**
     *  流程子用例排序
     */
    private Integer sort;

}
