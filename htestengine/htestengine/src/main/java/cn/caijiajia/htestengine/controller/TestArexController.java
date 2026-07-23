package cn.caijiajia.htestengine.controller;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestengine.domain.ConfFunctionDO;
import cn.caijiajia.htestengine.domain.TestAgent;
import cn.caijiajia.htestengine.domain.TestArexAgent;
import cn.caijiajia.htestengine.service.TestArexService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.util.List;

/**
 * @author chenjincheng@lattebank.com
 * @version 1.0
 * @date 2024/12/5 16:51
 */

@RestController
@Slf4j
@RequestMapping("/test/arex")
public class TestArexController {

    @Autowired
    private TestArexService testArexService;


    /**
     * 验证参数响应不一致问题
     * @return
     */
    @GetMapping("/resp/diff")
    public List<TestArexAgent> listAllTestAgent() {
        return testArexService.listAllTestAgent();
    }

    /**
     * 验证子调用参数类型不一致
     * @return
     */
    @GetMapping("/param/type/diff")
    public ConfFunctionDO paramTypeDiff(@RequestParam(value = "caseId", required = false) Long caseId,
                                        @RequestParam(value = "env", required = false) String env,
                                        @RequestParam(value = "id", required = false) Long id) {
        return testArexService.paramTypeDiff(caseId, env, id);
    }


    /**
     * 验证子调用多个参数
     * @return
     */
    @GetMapping("/param/more/diff")
    public ConfFunctionDO paramMoreDiff(@RequestParam(value = "functionName", required = false) String functionName,
                                        @RequestParam(value = "id", required = false) Long id,
                                        @RequestParam(value = "name", required = false) String name) {
        return testArexService.paramMoreDiff(functionName, id, name);
    }

    /**
     * 验证子调用少个参数
     * @return
     */
    @GetMapping("/param/less/diff")
    public ConfFunctionDO paramLessDiff(@RequestParam(value = "functionName", required = false) String functionName) {
        return testArexService.paramLessDiff(functionName);
    }


}
