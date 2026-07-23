package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/21 16:28
 **/
@Data
public class SectionSortDetail {

    private Long sectionId;

    private List<Long> stepIds;
}
