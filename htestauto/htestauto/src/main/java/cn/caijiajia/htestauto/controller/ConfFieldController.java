package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.service.ConfFieldService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @Author hanmei
 * @Description
 * @Date 2024/8/22 11:16
 **/
@RestController
@RequestMapping("/conf/field")
public class ConfFieldController {

    @Resource
    private ConfFieldService confFieldService;


}
