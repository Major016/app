package cn.caijiajia.htestauto.common.req.web;

import cn.caijiajia.htestauto.common.req.PageBaseQuery;
import cn.caijiajia.htestauto.dto.enums.TestEntityTypeEnum;
import io.swagger.models.auth.In;
import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/19 17:21
 **/
@Data
public class QueryTestEntityReq extends PageBaseQuery {

    // 模板ID
    private Long id;

    //模板名字
    private String name;
    //模板负责人
    private String owner;

    //模板所属应用
    private String appName;

    //模板类型
    private Integer type= TestEntityTypeEnum.WEB.getCode();

    // 模板类型列表
    private List<Integer> typeList;

    // 模板状态列表
    private List<String> statusList;

    /**
     * 执行引擎
     */
    private List<String> execEngineList;

    /**
     * 所属组
     */
    private String org;

    /**
     * 创建时间
     */
    private List<String> startTime;
}
