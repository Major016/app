package cn.caijiajia.htestengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author chenxiao
 * @date 2024/1/23
 * 请求入口，参数对应不同环境的值
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryEnvValueDTO {

    private String env;

    private String value;
}
