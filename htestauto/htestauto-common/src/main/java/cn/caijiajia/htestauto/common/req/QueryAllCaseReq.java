package cn.caijiajia.htestauto.common.req;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/3/5
 */
@Data
public class QueryAllCaseReq extends PageBaseQuery{

    private Long id;

    /** 用例ID或者名称 */
    private String name;

    /** 用例所模块 */
    private String scopeId;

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

    /**
     * 用例用途
     */
    private List<Integer> purposeList;

    /**
     * 测试对象
     */
    private List<Integer> entityTypeList;

    /** 负责人中文名List */
    private List<String> ownerList;

    /** 负责人中文名 */
    private String owner;

    /**
     * 所属组
     */
    private String org;

    private List<String> startTime;

    private List<String> endTime;

    private String projectId;

    private String scopeName;

    private Integer isRelatedCaseSet;
}
