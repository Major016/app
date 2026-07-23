package cn.caijiajia.htestauto.common.req.web;

import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/10/9 16:47
 **/
@Data
public class StepFieldSwitchRelation {

    List<String> oldFields;

    List<String> newFields;

    List<Long> oldFieldIds;

    List<Long> newFieldIds;


}
