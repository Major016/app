package cn.caijiajia.htestcoverage.common.resp;

import cn.caijiajia.htestcoverage.common.vo.MysqlInstance;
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
