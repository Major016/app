package cn.caijiajia.htestauto.controller.mock;

import cn.caijiajia.htestauto.common.req.QueryConfFunctionReq;
import cn.caijiajia.htestauto.common.req.mock.AddMockFunctionReq;
import cn.caijiajia.htestauto.common.req.mock.QueryMockFunctionReq;
import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.common.resp.mock.MockConfFunctionVO;
import cn.caijiajia.htestauto.domain.ConfVariable;
import cn.caijiajia.htestauto.service.mock.MockConfFunctionService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.github.pagehelper.PageHelper;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author hanmei
 * @Description
 * @Date 2025/7/7 17:38
 **/

@RestController
@RequestMapping("/standard/mock/conf")
public class MockConfFunctionController {

    @Resource
    private MockConfFunctionService mockConfFunctionService;

    @PostMapping("/function/list")
    public CommonResp<List<MockConfFunctionVO>> queryList(@RequestBody(required = false) QueryMockFunctionReq req) {
        if (req == null) {
            req = new QueryMockFunctionReq();
        }
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
        return CommonRespUtils.success(mockConfFunctionService.queryList(req));
    }

    @PostMapping("/function/add")
    public CommonResp<Long> addMockfFunction(@RequestBody AddMockFunctionReq req) {
        return CommonRespUtils.success(mockConfFunctionService.addMockFunc(req));
    }

    @PostMapping("/function/update")
    public CommonResp<Long> updateMockFunction(@RequestBody AddMockFunctionReq req) {
        return CommonRespUtils.success(mockConfFunctionService.updateMockFunc(req));
    }


    @ApiOperation("获取mock变量配置")
    @GetMapping("/variable/map")
    public CommonResp<Map<String,String>> getMockVariableConfig() {

        return CommonRespUtils.success(mockConfFunctionService.getMockVariableMap());
    }

    @ApiOperation("获取mock变量配置")
    @GetMapping("/variable/list")
    public CommonResp<List<ConfVariable>> getMockVariableList() {

        return CommonRespUtils.success(mockConfFunctionService.getMockVariableList());
    }

}
