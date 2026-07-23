package cn.caijiajia.htestauto.common.req.web;

import cn.caijiajia.htestauto.common.vo.web.TestSectionContentVO;
import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/29 19:43
 **/
@Data
public class ScriptBuildEntityReq {

    private Long taskId;

    /** 片段信息 */
    private List<TestSectionContentVO> testSectionVOList;

    /**
     * 片段信息 ：sort、name、
     * 步骤信息 ：所在片段、name、type、code_detail、sort
     * 关键字  ：
     */

}
