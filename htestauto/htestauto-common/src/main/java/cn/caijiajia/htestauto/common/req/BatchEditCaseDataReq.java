package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.common.resp.CaseInfoResp;
import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/12/3 18:17
 **/
@Data
public class BatchEditCaseDataReq {

    /** 需要批量编辑的，用例ids*/
    private List<Long> caseIds;

    /** 是否全量粘贴、全量删除 */
    private Boolean all = Boolean.FALSE;

    /** 剪切板：复制的用例记录*/
    private CaseInfoResp caseInfoResp;

    /** 当前用户*/
    private String owner;

    /** 环境 */
    private String env = "SIT";
}
