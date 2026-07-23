package cn.caijiajia.htestauto.appdto;

import lombok.Data;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/11/27 19:32
 */

@Data
public class TaskInfoAndColumn extends TaskInfoDTO{

    /**
     * 执行用例总数
     */
    private Integer total;

    /**
     * 执行成功用例数
     */
    private Integer success;

    /**
     * 执行失败用例数
     */
    private Integer fail;

    /**
     * 通过率
     */
    private Double passRate;

}
