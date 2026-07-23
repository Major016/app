package cn.caijiajia.htestengine.common.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/6/19 11:43
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutePythonVO {

    String fileMark;

    String codeDetail;

    List<Object> params;

    Map<String,String> fileMarkAndModuleCodeMap;
}
