package cn.caijiajia.htestauto.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/3/12 11:11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowSubCaseSortReq {
    /**
     * 流程用例Id
     */
    private Long id;

    /**
     * 流程子用例Ids
     */
    private List<Long> subCaseIds;
}
