package cn.caijiajia.htestengine.comp;

import cn.caijiajia.htestengine.common.vo.ExecuteDbVO;
import cn.caijiajia.htestengine.exception.HTestEngineException;
import cn.caijiajia.htestengine.utils.HttpClientUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


/**
 * @author chenxiao
 * @date 2024/2/2
 * sql操作，通过egress网关转发到sit 环境的engine执行
 */
@Component
@Slf4j
public class SqlExecuteProxy {

    @Value("${proxy.db.url}")
    public String proxyDbUrl;


    public JSONArray executeSqlToSit(ExecuteDbVO dbVO) {
        try{
            String resp = HttpClientUtils.doPostJson(proxyDbUrl, null, null, JSON.toJSONString(dbVO));
            return JSON.parseArray(resp);
        }catch (Exception e){
            //只有生产环境才会执行
            log.error("执行语句出错：{}",e);
            throw new HTestEngineException(e.getMessage());
        }

    }

}
