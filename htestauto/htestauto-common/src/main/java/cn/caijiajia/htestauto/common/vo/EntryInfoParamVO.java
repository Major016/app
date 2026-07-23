package cn.caijiajia.htestauto.common.vo;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @author chenxiao
 * @date 2024/4/13
 */
@Data
public class EntryInfoParamVO extends EntryInfoVO {

    /** 请求入口中的参数列表 */
    private List<EntryParamVO> params = Collections.emptyList();
}
