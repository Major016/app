package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/22
 * 查询任务下的用例列表
 */
@Data
public class QueryTaskCaseReq extends PageBaseQuery {

    /** 任务编号 */
    private Long taskId;

    /** 用例ID或者名称 */
    private String name;

    /** 用例类型
     * 1-单用例；2-流程用例；3-子用例
     * */
    private List<Integer> typeList;

    /** 用例性质 */
    private List<Integer> natureList;

    /** 状态 */
    private List<String> statusList;

    /** 优先级 */
    private List<String> priorityList;

    /** 负责人中文名 */
    private List<String> ownerList;
}
