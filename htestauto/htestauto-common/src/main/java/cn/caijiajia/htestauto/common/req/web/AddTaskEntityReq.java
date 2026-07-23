package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 15:22
 **/
@Data
public class AddTaskEntityReq {

    /** 复制用的实体Id,为旧的Ids */
    private List<Long> entityIds;

    /** 模板来源：1-新增, 2-复用 3-复制*/
    private Integer source=1;
}
