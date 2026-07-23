package cn.caijiajia.htestconfig.common.resp;

import cn.caijiajia.htestconfig.common.vo.MysqlInstance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MysqlInstanceResp {

    private MysqlInstance instance;

}
