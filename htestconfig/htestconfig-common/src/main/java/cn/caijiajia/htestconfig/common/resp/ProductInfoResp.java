package cn.caijiajia.htestconfig.common.resp;

import cn.caijiajia.htestconfig.common.vo.ProductInfoVo;
import lombok.Data;
import java.util.List;

/**
 * @author chenjincheng
 * @date 2028/08/27
 */
@Data
public class ProductInfoResp {

    private List<ProductInfoVo> list;

    /** 总数 */
    private Long total;

    /** 页长 */
    private Integer pageSize;

    /** 页号 */
    private Integer pageNum;

}
