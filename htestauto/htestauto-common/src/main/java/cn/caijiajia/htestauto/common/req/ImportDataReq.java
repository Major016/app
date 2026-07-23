package cn.caijiajia.htestauto.common.req;

import cn.caijiajia.htestauto.dto.CaseDataBasicVo;
import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/7/1 18:03
 */
@Data
public class ImportDataReq {

    /**
     *  用例id
     */
    private Long caseId;

    /**
     *  json字符串
     */
    private String jsonValue;

    /**
     *  环境
     */
    private String env = "SIT";

    /**
     *  开始导入位置
     */
    private String start;

    /**
     *  用例数据
     */
    private CaseDataBasicVo caseData;

}
