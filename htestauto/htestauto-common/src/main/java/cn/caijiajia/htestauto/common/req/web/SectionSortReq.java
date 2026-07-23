package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/20 18:45
 **/
@Data
public class SectionSortReq {

    /**
     * 模版id
     */
    private Long entityId;

    private List<SectionSortDetail> sections;
}
