package cn.caijiajia.htestengine.dto;

import cn.caijiajia.cloud.service.oss.api.common.OssStore;
import cn.caijiajia.cloud.service.oss.api.common.SerializerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import cn.caijiajia.htestauto.dto.*;

import java.io.Serializable;
import java.util.List;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/5/22 11:23
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@OssStore(keys = "key")
public  class ActionRunLogContentDTO<T> implements Serializable {

    private static final long serialVersionUID = -8412102445773507023L;

    //,serializer= SerializerType.PROTO_STUFF
    /**
     * 存入Oss桶的文件名
     */
    private String key;

    /**
     * 存入Oss桶的数据
     */
    private List<T> data;


}
