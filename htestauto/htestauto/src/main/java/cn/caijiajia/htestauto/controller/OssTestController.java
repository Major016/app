package cn.caijiajia.htestauto.controller;

import cn.caijiajia.htestauto.common.resp.CommonResp;
import cn.caijiajia.htestauto.service.HTestEngineOssService;
import cn.caijiajia.htestauto.service.OssStorageService;
import cn.caijiajia.htestauto.utils.CommonRespUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

import static cn.caijiajia.htestauto.dto.contant.RedisKeyConstant.REDIS_KEY_PREFIX;

/**
 * @author chenxiao
 * @date 2024/3/21
 */
@RestController
@Slf4j
public class OssTestController {

    @Resource
    private OssStorageService ossStorageService;

    @Resource
    private HTestEngineOssService hTestEngineOssService;

    /** 获取临时下载地址 */
    @GetMapping("/test/oss/download")
    public CommonResp<String> getDownloadUrl(@RequestParam String filename) {
        String url = ossStorageService.getDownloadUrl(filename);
        log.info("临时下载地址: {}", url);
        return CommonRespUtils.success(url);
    }

    /** 测试上传json内容 */
    @PostMapping("/test/oss/upload")
    public CommonResp<String> uploadJSONContent(@RequestParam String filename, @RequestBody JSONObject jsonObject) {
        ossStorageService.uploadJSONFile(filename, jsonObject.toJSONString());
        return CommonRespUtils.success();
    }

    @GetMapping("/test/detail/download")
    public CommonResp<String> test(@RequestParam String filepath) {
        return CommonRespUtils.success(hTestEngineOssService.getLogDetailContent(filepath));
    }

    @GetMapping("/get/redis/{name}")
    public CommonResp<Object> getRedis(@PathVariable String name) {
        Object redisObj = ossStorageService.getRedis(name);
        return CommonRespUtils.success(redisObj);
    }

    @DeleteMapping("/delete/redis/{key}/{childKey}")
    public CommonResp<String> deleteRedis(@PathVariable String key, @PathVariable String childKey) {
        ossStorageService.deleteRedis(key, childKey);
        return CommonRespUtils.success();
    }
}
