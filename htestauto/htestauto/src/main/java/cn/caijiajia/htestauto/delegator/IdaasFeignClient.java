package cn.caijiajia.htestauto.delegator;

import cn.caijiajia.htestauto.common.resp.EmployeeResp;
import cn.caijiajia.htestauto.common.resp.OrgResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

import static cn.caijiajia.htestauto.delegator.IdaasFeignClient.ROOT_URL_INNERSSO;
import static cn.caijiajia.htestauto.delegator.IdaasFeignClient.SERVICE_NAME;

/**
 * @author chenxiao
 * @date 2024/2/29
 */
@FeignClient(value = SERVICE_NAME, path = ROOT_URL_INNERSSO)
public interface IdaasFeignClient {

    String SERVICE_NAME ="idaas";
    String ROOT_URL_INNERSSO = "/idaas";

    @GetMapping(value = "/migration-innersso/innersso-api/employees")
    List<EmployeeResp> employees(@RequestParam(name="p_e",defaultValue ="shuhe") String pe);

    @GetMapping(value = "/migration-innersso/vo-api/orgs")
    List<OrgResp> listOrg();

}
