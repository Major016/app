package cn.caijiajia.htestauto.common.resp;

import lombok.Data;

import java.util.List;

/**
 * @author chenxiao
 * @date 2024/2/22
 */
@Data
public class HTestOnePageResp {

    private Integer itemCount;

    private Integer pageCount;

    private List<Object> listObject;
}
