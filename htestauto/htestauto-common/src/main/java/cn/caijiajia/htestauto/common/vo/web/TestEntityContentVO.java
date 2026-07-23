package cn.caijiajia.htestauto.common.vo.web;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 14:58
 **/
@Data
public class TestEntityContentVO {

    /** 模板id */
    private Long id;

//    /** 类型，1-API;2-WEB;3-DBS;4-APP
//     * @see cn.caijiajia.htestauto.dto.enums.TestEntityTypeEnum
//     * */
//    private Integer type;
//
//    /** 状态
//     * 状态：接口状态（来源于apicenter）
//     * 模板状态（NEW-新建、DESIGN-设计中、ONLINE-已发布、OFFLINE-已下线、ABANDONED-已废弃）
//     * */
//    private String status;
//
//    /** 脚本语言：python、sql */
//    private String scriptType;
//
//    /** playwright、selenium */
//    private String execEngine;
//
//    /** 测试模块ID，当类型=API,该字段为空 */
//    private String scopeId;
//
//    /** 应用名称 */
//    private String appName;
//
//    /** 负责人中文名 */
//    private String owner;
//
//    /** 负责人所在组 */
//    private String org;
//
//    /** 描述 */
//    private String description;

    /** 片段信息 */
    private List<TestSectionContentVO> testSectionVOList;



}
