package cn.caijiajia.htestauto.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@AllArgsConstructor
@Builder
@NoArgsConstructor
@Data
public class SetItemsReq implements Serializable {
    private static final long serialVersionUID = -533276266237862025L;

    /**
     * 操作类型1新增；2删除
     */
    private Integer operateType;

    private List<SetItemsValueReq> setItemsValueReqs;
}
